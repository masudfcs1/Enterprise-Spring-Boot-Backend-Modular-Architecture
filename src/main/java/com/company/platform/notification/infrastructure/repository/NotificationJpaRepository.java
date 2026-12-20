package com.company.platform.notification.infrastructure.repository;

import com.company.platform.notification.domain.entity.NotificationEntity;
import com.company.platform.notification.domain.model.NotificationChannel;
import com.company.platform.notification.domain.model.NotificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, UUID> {

    Page<NotificationEntity> findByUserIdAndChannel(UUID userId, NotificationChannel channel, Pageable pageable);

    Page<NotificationEntity> findByUserId(UUID userId, Pageable pageable);

    Optional<NotificationEntity> findByIdAndUserId(UUID id, UUID userId);

    long countByUserIdAndChannelAndStatus(UUID userId, NotificationChannel channel, NotificationStatus status);
}
