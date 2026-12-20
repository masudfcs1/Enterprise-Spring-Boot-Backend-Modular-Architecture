package com.company.platform.notification.api;

import com.company.platform.notification.api.dto.NotificationDto;

import java.util.UUID;

public interface NotificationFacade {
    NotificationDto sendInApp(UUID userId, UUID organizationId, String type, String title, String body);

    long countUnread(UUID userId);
}
