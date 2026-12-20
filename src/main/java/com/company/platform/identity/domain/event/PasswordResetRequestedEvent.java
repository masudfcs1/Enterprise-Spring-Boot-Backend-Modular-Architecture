package com.company.platform.identity.domain.event;

import java.time.Instant;
import java.util.UUID;

public record PasswordResetRequestedEvent(
        UUID userId,
        String email,
        String resetToken,
        Instant expiresAt,
        Instant occurredAt
) {
}
