package com.company.platform.organization.api;

import com.company.platform.organization.api.dto.OrganizationDto;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationFacade {
    Optional<OrganizationDto> findById(UUID organizationId);

    boolean isMember(UUID organizationId, UUID userId);

    boolean hasMinimumRole(UUID organizationId, UUID userId, String minimumRole);
}
