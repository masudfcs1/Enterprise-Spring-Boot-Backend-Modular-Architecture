package com.company.platform.user.api.dto;

import java.time.Instant;
import java.util.UUID;

public record UserProfileDto(
        UUID id,
        UUID userId,
        String firstName,
        String lastName,
        String displayName,
        String bio,
        String avatarUrl,
        String phoneNumber,
        String jobTitle,
        String department,
        String timezone,
        String locale,
        String status,
        Instant createdAt,
        Instant updatedAt
) {
}
