package com.company.platform.file.infrastructure.repository;

import com.company.platform.file.domain.entity.FileMetadataEntity;
import com.company.platform.file.domain.model.FileStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FileMetadataJpaRepository extends JpaRepository<FileMetadataEntity, UUID> {

    Optional<FileMetadataEntity> findByIdAndStatus(UUID id, FileStatus status);

    Page<FileMetadataEntity> findByOrganizationIdAndStatus(UUID organizationId, FileStatus status, Pageable pageable);

    Page<FileMetadataEntity> findByUploadedByAndStatus(UUID uploadedBy, FileStatus status, Pageable pageable);
}
