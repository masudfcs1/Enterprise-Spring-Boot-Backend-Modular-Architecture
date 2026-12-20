package com.company.platform.notification.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateNotificationPreferenceRequest(
        @NotBlank @Pattern(regexp = "^(WELCOME|EMAIL_VERIFICATION|PASSWORD_RESET|ORGANIZATION_INVITE|SECURITY_ALERT|SYSTEM)$") String type,
        @NotBlank @Pattern(regexp = "^(IN_APP|EMAIL)$") String channel,
        boolean enabled
) {
}
