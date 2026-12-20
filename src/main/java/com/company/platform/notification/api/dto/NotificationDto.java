package com.company.platform.notification.api.dto;

import java.time.Instant;
import java.util.UUID;

public record NotificationDto(
        UUID id,
        UUID userId,
        UUID organizationId,
        String type,
        String channel,
        String title,
        String body,
        String status,
        Instant sentAt,
        Instant readAt,
        Instant createdAt
) {
}
