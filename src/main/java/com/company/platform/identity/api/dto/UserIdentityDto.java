package com.company.platform.identity.api.dto;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record UserIdentityDto(
        UUID id,
        String email,
        String status,
        boolean emailVerified,
        Set<String> roles,
        Set<String> permissions,
        Instant createdAt
) {
}
