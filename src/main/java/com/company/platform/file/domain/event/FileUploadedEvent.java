package com.company.platform.file.domain.event;

import java.time.Instant;
import java.util.UUID;

public record FileUploadedEvent(
        UUID fileId,
        UUID organizationId,
        UUID uploadedBy,
        String originalFilename,
        long sizeBytes,
        String contentType,
        Instant occurredAt
) {
}
