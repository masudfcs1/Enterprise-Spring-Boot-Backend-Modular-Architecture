package com.company.platform.notification.application.service;

import com.company.platform.identity.api.IdentityFacade;
import com.company.platform.identity.domain.event.PasswordResetRequestedEvent;
import com.company.platform.identity.domain.event.UserRegisteredEvent;
import com.company.platform.notification.api.NotificationFacade;
import com.company.platform.notification.api.dto.NotificationDto;
import com.company.platform.notification.application.port.EmailSenderPort;
import com.company.platform.notification.domain.entity.NotificationEntity;
import com.company.platform.notification.domain.entity.NotificationPreferenceEntity;
import com.company.platform.notification.domain.model.NotificationChannel;
import com.company.platform.notification.domain.model.NotificationStatus;
import com.company.platform.notification.domain.model.NotificationType;
import com.company.platform.notification.infrastructure.repository.NotificationJpaRepository;
import com.company.platform.notification.infrastructure.repository.NotificationPreferenceJpaRepository;
import com.company.platform.notification.web.mapper.NotificationWebMapper;
import com.company.platform.notification.web.request.UpdateNotificationPreferenceRequest;
import com.company.platform.notification.web.response.NotificationPreferenceResponse;
import com.company.platform.organization.domain.event.OrganizationMemberAddedEvent;
import com.company.platform.shared.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationApplicationService implements NotificationFacade {

    private final NotificationJpaRepository notificationRepository;
    private final NotificationPreferenceJpaRepository preferenceRepository;
    private final IdentityFacade identityFacade;
    private final EmailSenderPort emailSenderPort;
    private final NotificationWebMapper mapper;
    private final Clock clock;

    public NotificationApplicationService(
            NotificationJpaRepository notificationRepository,
            NotificationPreferenceJpaRepository preferenceRepository,
            IdentityFacade identityFacade,
            EmailSenderPort emailSenderPort,
            NotificationWebMapper mapper,
            Clock clock) {
        this.notificationRepository = notificationRepository;
        this.preferenceRepository = preferenceRepository;
        this.identityFacade = identityFacade;
        this.emailSenderPort = emailSenderPort;
        this.mapper = mapper;
        this.clock = clock;
    }

    @ApplicationModuleListener
    public void onUserRegistered(UserRegisteredEvent event) {
        sendInApp(event.userId(), null, NotificationType.WELCOME.name(),
                "Welcome to Enterprise Platform",
                "Hi " + event.firstName() + ", your account has been created. Please verify your email address.");
        dispatchEmailIfEnabled(event.userId(), event.email(), null, NotificationType.EMAIL_VERIFICATION,
                "Verify your email address",
                "Please verify your email using your one-time verification token.");
    }

    @ApplicationModuleListener
    public void onPasswordResetRequested(PasswordResetRequestedEvent event) {
        dispatchEmailIfEnabled(event.userId(), event.email(), null, NotificationType.PASSWORD_RESET,
                "Password reset requested",
                "A password reset was requested for your account.");
    }

    @ApplicationModuleListener
    public void onOrganizationMemberAdded(OrganizationMemberAddedEvent event) {
        sendInApp(event.memberUserId(), event.organizationId(), NotificationType.ORGANIZATION_INVITE.name(),
                "Added to " + event.organizationName(),
                "You have been added to organization " + event.organizationName() + " with role " + event.role() + ".");
        identityFacade.findUserById(event.memberUserId()).ifPresent(user ->
                dispatchEmailIfEnabled(user.id(), user.email(), event.organizationId(), NotificationType.ORGANIZATION_INVITE,
                        "Added to " + event.organizationName(),
                        "You were added to " + event.organizationName() + " as " + event.role() + "."));
    }

    @Override
    @Transactional
    public NotificationDto sendInApp(UUID userId, UUID organizationId, String type, String title, String body) {
        NotificationType notifType = NotificationType.valueOf(type);
        Instant now = clock.instant();
        NotificationEntity entity = NotificationEntity.create(
                userId, organizationId, notifType, NotificationChannel.IN_APP, title, body, null, now);
        entity.markSent(now);
        return mapper.toDto(notificationRepository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public long countUnread(UUID userId) {
        return notificationRepository.countByUserIdAndChannelAndStatus(userId, NotificationChannel.IN_APP, NotificationStatus.SENT);
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> listForUser(UUID userId, Pageable pageable) {
        return notificationRepository.findByUserId(userId, pageable).map(mapper::toDto);
    }

    @Transactional
    public NotificationDto markAsRead(UUID notificationId, UUID userId) {
        NotificationEntity entity = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", notificationId));
        entity.markRead(clock.instant());
        return mapper.toDto(notificationRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<NotificationPreferenceResponse> getPreferences(UUID userId) {
        return preferenceRepository.findByUserId(userId).stream()
                .map(mapper::toPreferenceResponse)
                .toList();
    }

    @Transactional
    public NotificationPreferenceResponse updatePreference(UUID userId, UpdateNotificationPreferenceRequest request) {
        NotificationType type = NotificationType.valueOf(request.type());
        NotificationChannel channel = NotificationChannel.valueOf(request.channel());
        Instant now = clock.instant();

        NotificationPreferenceEntity pref = preferenceRepository
                .findByUserIdAndTypeAndChannel(userId, type, channel)
                .map(existing -> {
                    existing.setEnabled(request.enabled(), now);
                    return existing;
                })
                .orElseGet(() -> NotificationPreferenceEntity.create(userId, type, channel, request.enabled(), now));

        return mapper.toPreferenceResponse(preferenceRepository.save(pref));
    }

    private void dispatchEmailIfEnabled(UUID userId, String email, UUID orgId, NotificationType type, String subject, String body) {
        boolean enabled = preferenceRepository.findByUserIdAndTypeAndChannel(userId, type, NotificationChannel.EMAIL)
                .map(NotificationPreferenceEntity::isEnabled)
                .orElse(true);
        if (!enabled) {
            return;
        }
        Instant now = clock.instant();
        NotificationEntity entity = NotificationEntity.create(
                userId, orgId, type, NotificationChannel.EMAIL, subject, body, null, now);
        try {
            emailSenderPort.send(email, subject, body);
            entity.markSent(now);
        } catch (RuntimeException ex) {
            entity.markFailed(ex.getMessage());
        }
        notificationRepository.save(entity);
    }
}
