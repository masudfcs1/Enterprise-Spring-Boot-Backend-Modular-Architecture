package com.company.platform.identity.domain.event;

import java.time.Instant;
import java.util.UUID;

public record UserRegisteredEvent(
        UUID userId,
        String email,
        String firstName,
        String lastName,
        String verificationToken,
        Instant occurredAt
) {
}
