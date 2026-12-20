package com.company.platform.identity.domain.event;

import java.time.Instant;
import java.util.UUID;

public record UserAuthenticatedEvent(
        UUID userId,
        String email,
        String ipAddress,
        String userAgent,
        Instant occurredAt
) {
}
