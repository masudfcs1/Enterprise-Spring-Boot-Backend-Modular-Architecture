package com.company.platform.audit.api.dto;

import java.time.Instant;
import java.util.UUID;

public record AuditLogDto(
        UUID id,
        UUID actorId,
        String actorEmail,
        UUID organizationId,
        String category,
        String action,
        String entityType,
        String entityId,
        String description,
        String metadata,
        String ipAddress,
        String userAgent,
        String correlationId,
        Instant occurredAt
) {
}
