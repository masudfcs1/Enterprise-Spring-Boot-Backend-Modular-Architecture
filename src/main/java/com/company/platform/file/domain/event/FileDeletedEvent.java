package com.company.platform.file.domain.event;

import java.time.Instant;
import java.util.UUID;

public record FileDeletedEvent(
        UUID fileId,
        UUID organizationId,
        UUID deletedBy,
        String originalFilename,
        Instant occurredAt
) {
}
