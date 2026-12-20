package com.company.platform.file.application.service;

import com.company.platform.file.api.FileFacade;
import com.company.platform.file.api.dto.FileMetadataDto;
import com.company.platform.file.application.port.StorageProviderPort;
import com.company.platform.file.domain.entity.FileMetadataEntity;
import com.company.platform.file.domain.event.FileDeletedEvent;
import com.company.platform.file.domain.event.FileUploadedEvent;
import com.company.platform.file.domain.model.FileStatus;
import com.company.platform.file.infrastructure.repository.FileMetadataJpaRepository;
import com.company.platform.file.web.mapper.FileWebMapper;
import com.company.platform.organization.api.OrganizationFacade;
import com.company.platform.shared.exception.BusinessRuleException;
import com.company.platform.shared.exception.ForbiddenException;
import com.company.platform.shared.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;

@Service
public class FileApplicationService implements FileFacade {

    private final FileMetadataJpaRepository fileRepository;
    private final StorageProviderPort storageProvider;
    private final OrganizationFacade organizationFacade;
    private final FileWebMapper mapper;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;
    private final long maxSizeBytes;

    public FileApplicationService(
            FileMetadataJpaRepository fileRepository,
            StorageProviderPort storageProvider,
            OrganizationFacade organizationFacade,
            FileWebMapper mapper,
            ApplicationEventPublisher eventPublisher,
            Clock clock,
            @Value("${app.storage.max-size-bytes:26214400}") long maxSizeBytes) {
        this.fileRepository = fileRepository;
        this.storageProvider = storageProvider;
        this.organizationFacade = organizationFacade;
        this.mapper = mapper;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
        this.maxSizeBytes = maxSizeBytes;
    }

    public record DownloadedFile(FileMetadataDto metadata, byte[] content) {}

    @Override
    @Transactional(readOnly = true)
    public Optional<FileMetadataDto> findMetadataById(UUID fileId) {
        return fileRepository.findByIdAndStatus(fileId, FileStatus.ACTIVE).map(mapper::toDto);
    }

    @Transactional
    public FileMetadataDto upload(MultipartFile file, UUID organizationId, UUID actorId, boolean isPlatformAdmin) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleException("EMPTY_FILE", "Uploaded file must not be empty");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BusinessRuleException("FILE_TOO_LARGE", "File exceeds maximum allowed size");
        }
        if (organizationId != null && !isPlatformAdmin && !organizationFacade.isMember(organizationId, actorId)) {
            throw new ForbiddenException("NOT_ORGANIZATION_MEMBER", "You do not belong to the target organization");
        }

        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read uploaded file stream", ex);
        }

        String checksum = sha256Hex(content);
        UUID fileId = UUID.randomUUID();
        String originalName = sanitizeFilename(file.getOriginalFilename());
        String storedName = fileId + "_" + originalName;
        String scope = organizationId != null ? "org/" + organizationId : "user/" + actorId;
        String storageKey = scope + "/" + storedName;
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        storageProvider.store(storageKey, new ByteArrayInputStream(content), content.length, contentType);

        Instant now = clock.instant();
        FileMetadataEntity entity = FileMetadataEntity.create(
                fileId, organizationId, actorId, originalName, storedName, storageKey,
                storageProvider.provider(), storageProvider.bucketName(), contentType,
                content.length, checksum, null, now);
        fileRepository.save(entity);

        eventPublisher.publishEvent(new FileUploadedEvent(
                fileId, organizationId, actorId, originalName, content.length, contentType, now));
        return mapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public DownloadedFile download(UUID fileId, UUID actorId, boolean isPlatformAdmin) {
        FileMetadataEntity entity = fileRepository.findByIdAndStatus(fileId, FileStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("File", fileId));
        enforceAccess(entity, actorId, isPlatformAdmin);
        byte[] bytes = storageProvider.load(entity.getStorageKey());
        return new DownloadedFile(mapper.toDto(entity), bytes);
    }

    @Transactional(readOnly = true)
    public FileMetadataDto getMetadata(UUID fileId, UUID actorId, boolean isPlatformAdmin) {
        FileMetadataEntity entity = fileRepository.findByIdAndStatus(fileId, FileStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("File", fileId));
        enforceAccess(entity, actorId, isPlatformAdmin);
        return mapper.toDto(entity);
    }

    @Transactional(readOnly = true)
    public Page<FileMetadataDto> listFiles(UUID organizationId, UUID actorId, boolean isPlatformAdmin, Pageable pageable) {
        if (organizationId != null) {
            if (!isPlatformAdmin && !organizationFacade.isMember(organizationId, actorId)) {
                throw new ForbiddenException("NOT_ORGANIZATION_MEMBER", "You do not belong to this organization");
            }
            return fileRepository.findByOrganizationIdAndStatus(organizationId, FileStatus.ACTIVE, pageable).map(mapper::toDto);
        }
        return fileRepository.findByUploadedByAndStatus(actorId, FileStatus.ACTIVE, pageable).map(mapper::toDto);
    }

    @Transactional
    public void delete(UUID fileId, UUID actorId, boolean isPlatformAdmin) {
        FileMetadataEntity entity = fileRepository.findByIdAndStatus(fileId, FileStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("File", fileId));
        enforceAccess(entity, actorId, isPlatformAdmin);
        entity.markDeleted(clock.instant());
        fileRepository.save(entity);
        storageProvider.delete(entity.getStorageKey());
        eventPublisher.publishEvent(new FileDeletedEvent(
                fileId, entity.getOrganizationId(), actorId, entity.getOriginalFilename(), clock.instant()));
    }

    private void enforceAccess(FileMetadataEntity entity, UUID actorId, boolean isPlatformAdmin) {
        if (isPlatformAdmin || entity.getUploadedBy().equals(actorId)) {
            return;
        }
        if (entity.getOrganizationId() != null && organizationFacade.isMember(entity.getOrganizationId(), actorId)) {
            return;
        }
        throw new ForbiddenException("FILE_ACCESS_DENIED", "You do not have access to this file");
    }

    private String sanitizeFilename(String raw) {
        if (raw == null || raw.isBlank()) {
            return "file.bin";
        }
        String name = raw.replace("\\", "/");
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String sha256Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(data));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }
}
