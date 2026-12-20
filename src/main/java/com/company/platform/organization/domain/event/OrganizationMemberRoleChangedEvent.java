package com.company.platform.organization.domain.event;

import java.time.Instant;
import java.util.UUID;

public record OrganizationMemberRoleChangedEvent(
        UUID organizationId,
        UUID memberUserId,
        String previousRole,
        String newRole,
        UUID actorUserId,
        Instant occurredAt
) {
}
