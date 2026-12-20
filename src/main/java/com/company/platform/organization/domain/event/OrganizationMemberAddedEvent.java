package com.company.platform.organization.domain.event;

import java.time.Instant;
import java.util.UUID;

public record OrganizationMemberAddedEvent(
        UUID organizationId,
        String organizationName,
        UUID memberUserId,
        String role,
        UUID actorUserId,
        Instant occurredAt
) {
}
