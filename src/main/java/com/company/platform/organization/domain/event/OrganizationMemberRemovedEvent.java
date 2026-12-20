package com.company.platform.organization.domain.event;

import java.time.Instant;
import java.util.UUID;

public record OrganizationMemberRemovedEvent(
        UUID organizationId,
        UUID memberUserId,
        UUID actorUserId,
        Instant occurredAt
) {
}
