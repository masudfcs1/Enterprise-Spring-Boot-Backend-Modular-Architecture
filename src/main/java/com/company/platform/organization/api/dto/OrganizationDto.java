package com.company.platform.organization.api.dto;

import java.time.Instant;
import java.util.UUID;

public record OrganizationDto(
        UUID id,
        String name,
        String slug,
        String description,
        String logoUrl,
        String status,
        UUID ownerId,
        Instant createdAt,
        Instant updatedAt
) {
}
