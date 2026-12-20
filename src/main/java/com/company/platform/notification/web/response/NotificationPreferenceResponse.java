package com.company.platform.notification.web.response;

import java.time.Instant;
import java.util.UUID;

public record NotificationPreferenceResponse(
        UUID id,
        String type,
        String channel,
        boolean enabled,
        Instant updatedAt
) {
}
