package com.company.platform.file.domain.entity;

import com.company.platform.file.domain.model.FileStatus;
import com.company.platform.file.domain.model.StorageProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "file_metadata")
public class FileMetadataEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "organization_id")
    private UUID organizationId;

    @Column(name = "uploaded_by", nullable = false)
    private UUID uploadedBy;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "stored_filename", nullable = false, length = 255)
    private String storedFilename;

    @Column(name = "storage_key", nullable = false, unique = true, length = 500)
    private String storageKey;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "storage_provider", nullable = false, columnDefinition = "storage_provider")
    private StorageProvider storageProvider;

    @Column(name = "bucket_name", length = 128)
    private String bucketName;

    @Column(name = "content_type", nullable = false, length = 128)
    private String contentType;

    @Column(name = "size_bytes", nullable = false)
    private long sizeBytes;

    @Column(name = "checksum_sha256", nullable = false, length = 64)
    private String checksumSha256;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "file_status")
    private FileStatus status = FileStatus.ACTIVE;

    @Column(name = "public_url", length = 1000)
    private String publicUrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    protected FileMetadataEntity() {
    }

    public static FileMetadataEntity create(UUID id, UUID organizationId, UUID uploadedBy, String originalFilename,
                                            String storedFilename, String storageKey, StorageProvider provider,
                                            String bucketName, String contentType, long sizeBytes,
                                            String checksumSha256, String publicUrl, Instant now) {
        FileMetadataEntity entity = new FileMetadataEntity();
        entity.id = id;
        entity.organizationId = organizationId;
        entity.uploadedBy = uploadedBy;
        entity.originalFilename = originalFilename;
        entity.storedFilename = storedFilename;
        entity.storageKey = storageKey;
        entity.storageProvider = provider;
        entity.bucketName = bucketName;
        entity.contentType = contentType;
        entity.sizeBytes = sizeBytes;
        entity.checksumSha256 = checksumSha256;
        entity.status = FileStatus.ACTIVE;
        entity.publicUrl = publicUrl;
        entity.createdAt = now;
        return entity;
    }

    @PrePersist
    void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public void markDeleted(Instant now) {
        this.status = FileStatus.DELETED;
        this.deletedAt = now;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public UUID getUploadedBy() { return uploadedBy; }
    public String getOriginalFilename() { return originalFilename; }
    public String getStoredFilename() { return storedFilename; }
    public String getStorageKey() { return storageKey; }
    public StorageProvider getStorageProvider() { return storageProvider; }
    public String getBucketName() { return bucketName; }
    public String getContentType() { return contentType; }
    public long getSizeBytes() { return sizeBytes; }
    public String getChecksumSha256() { return checksumSha256; }
    public FileStatus getStatus() { return status; }
    public String getPublicUrl() { return publicUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDeletedAt() { return deletedAt; }
}
