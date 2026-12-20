package com.company.platform.file.api.dto;

import java.time.Instant;
import java.util.UUID;

public record FileMetadataDto(
        UUID id,
        UUID organizationId,
        UUID uploadedBy,
        String originalFilename,
        String storageProvider,
        String contentType,
        long sizeBytes,
        String checksumSha256,
        String status,
        Instant createdAt
) {
}
