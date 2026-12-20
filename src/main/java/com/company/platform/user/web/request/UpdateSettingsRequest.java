package com.company.platform.user.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateSettingsRequest(
        @NotBlank @Size(max = 32) String theme,
        @NotBlank @Size(max = 16) String language,
        boolean emailNotificationsEnabled,
        boolean pushNotificationsEnabled,
        boolean marketingOptIn,
        boolean twoFactorEnabled
) {
}
