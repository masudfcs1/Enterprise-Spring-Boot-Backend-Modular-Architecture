package com.company.platform.organization.domain.event;

import java.time.Instant;
import java.util.UUID;

public record OrganizationCreatedEvent(
        UUID organizationId,
        String name,
        String slug,
        UUID ownerId,
        Instant occurredAt
) {
}
