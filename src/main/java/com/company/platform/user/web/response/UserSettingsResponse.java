package com.company.platform.user.web.response;

import java.time.Instant;
import java.util.UUID;

public record UserSettingsResponse(
        UUID id,
        String theme,
        String language,
        boolean emailNotificationsEnabled,
        boolean pushNotificationsEnabled,
        boolean marketingOptIn,
        boolean twoFactorEnabled,
        Instant updatedAt
) {
}
