package com.company.platform.identity.domain.event;

import java.time.Instant;
import java.util.UUID;

public record EmailVerifiedEvent(
        UUID userId,
        String email,
        Instant occurredAt
) {
}
