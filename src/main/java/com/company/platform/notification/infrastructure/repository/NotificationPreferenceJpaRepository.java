package com.company.platform.notification.infrastructure.repository;

import com.company.platform.notification.domain.entity.NotificationPreferenceEntity;
import com.company.platform.notification.domain.model.NotificationChannel;
import com.company.platform.notification.domain.model.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationPreferenceJpaRepository extends JpaRepository<NotificationPreferenceEntity, UUID> {

    List<NotificationPreferenceEntity> findByUserId(UUID userId);

    Optional<NotificationPreferenceEntity> findByUserIdAndTypeAndChannel(UUID userId, NotificationType type, NotificationChannel channel);
}
