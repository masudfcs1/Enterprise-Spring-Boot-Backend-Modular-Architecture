package com.company.platform.organization.web.response;

import java.time.Instant;
import java.util.UUID;

public record OrganizationMemberResponse(
        UUID id,
        UUID organizationId,
        UUID userId,
        String role,
        String status,
        UUID invitedBy,
        Instant joinedAt
) {
}
