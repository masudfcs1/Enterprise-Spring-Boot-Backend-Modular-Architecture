package com.company.platform.audit.application.service;

import com.company.platform.audit.api.AuditFacade;
import com.company.platform.audit.api.dto.AuditLogDto;
import com.company.platform.audit.domain.entity.AuditLogEntity;
import com.company.platform.audit.domain.model.AuditCategory;
import com.company.platform.audit.infrastructure.repository.AuditLogJpaRepository;
import com.company.platform.audit.web.mapper.AuditWebMapper;
import com.company.platform.file.domain.event.FileDeletedEvent;
import com.company.platform.file.domain.event.FileUploadedEvent;
import com.company.platform.identity.domain.event.EmailVerifiedEvent;
import com.company.platform.identity.domain.event.PasswordResetRequestedEvent;
import com.company.platform.identity.domain.event.UserAuthenticatedEvent;
import com.company.platform.identity.domain.event.UserLoggedOutEvent;
import com.company.platform.identity.domain.event.UserRegisteredEvent;
import com.company.platform.organization.domain.event.OrganizationCreatedEvent;
import com.company.platform.organization.domain.event.OrganizationMemberAddedEvent;
import com.company.platform.organization.domain.event.OrganizationMemberRemovedEvent;
import com.company.platform.organization.domain.event.OrganizationMemberRoleChangedEvent;
import org.slf4j.MDC;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class AuditApplicationService implements AuditFacade {

    private final AuditLogJpaRepository auditRepository;
    private final AuditWebMapper mapper;
    private final Clock clock;

    public AuditApplicationService(AuditLogJpaRepository auditRepository, AuditWebMapper mapper, Clock clock) {
        this.auditRepository = auditRepository;
        this.mapper = mapper;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void record(UUID actorId, String actorEmail, UUID organizationId, String category,
                       String action, String entityType, String entityId, String description, String metadata) {
        saveEntry(actorId, actorEmail, organizationId, AuditCategory.valueOf(category),
                action, entityType, entityId, description, metadata, null, null, clock.instant());
    }

    @ApplicationModuleListener
    public void onUserRegistered(UserRegisteredEvent event) {
        saveEntry(event.userId(), event.email(), null, AuditCategory.AUTH,
                "USER_REGISTERED", "User", event.userId().toString(),
                "New user account registered", null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onUserAuthenticated(UserAuthenticatedEvent event) {
        saveEntry(event.userId(), event.email(), null, AuditCategory.SECURITY,
                "USER_LOGIN_SUCCESS", "User", event.userId().toString(),
                "User authenticated successfully", null, event.ipAddress(), event.userAgent(), event.occurredAt());
    }

    @ApplicationModuleListener
    public void onUserLoggedOut(UserLoggedOutEvent event) {
        saveEntry(event.userId(), event.email(), null, AuditCategory.AUTH,
                "USER_LOGOUT", "User", event.userId().toString(),
                "User signed out and revoked refresh token family", null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onEmailVerified(EmailVerifiedEvent event) {
        saveEntry(event.userId(), event.email(), null, AuditCategory.AUTH,
                "EMAIL_VERIFIED", "User", event.userId().toString(),
                "User verified email address", null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onPasswordResetRequested(PasswordResetRequestedEvent event) {
        saveEntry(event.userId(), event.email(), null, AuditCategory.SECURITY,
                "PASSWORD_RESET_REQUESTED", "User", event.userId().toString(),
                "Password reset token issued", null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onOrganizationCreated(OrganizationCreatedEvent event) {
        saveEntry(event.ownerId(), null, event.organizationId(), AuditCategory.ORGANIZATION,
                "ORGANIZATION_CREATED", "Organization", event.organizationId().toString(),
                "Created organization: " + event.name(), null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onOrganizationMemberAdded(OrganizationMemberAddedEvent event) {
        saveEntry(event.actorUserId(), null, event.organizationId(), AuditCategory.ORGANIZATION,
                "ORGANIZATION_MEMBER_ADDED", "OrganizationMember", event.memberUserId().toString(),
                "Added user as " + event.role() + " to " + event.organizationName(), null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onOrganizationMemberRoleChanged(OrganizationMemberRoleChangedEvent event) {
        saveEntry(event.actorUserId(), null, event.organizationId(), AuditCategory.SECURITY,
                "ORGANIZATION_MEMBER_ROLE_CHANGED", "OrganizationMember", event.memberUserId().toString(),
                "Changed role from " + event.previousRole() + " to " + event.newRole(), null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onOrganizationMemberRemoved(OrganizationMemberRemovedEvent event) {
        saveEntry(event.actorUserId(), null, event.organizationId(), AuditCategory.ORGANIZATION,
                "ORGANIZATION_MEMBER_REMOVED", "OrganizationMember", event.memberUserId().toString(),
                "Removed member from organization", null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onFileUploaded(FileUploadedEvent event) {
        saveEntry(event.uploadedBy(), null, event.organizationId(), AuditCategory.FILE,
                "FILE_UPLOADED", "FileMetadata", event.fileId().toString(),
                "Uploaded file: " + event.originalFilename() + " (" + event.sizeBytes() + " bytes)", null, null, null, event.occurredAt());
    }

    @ApplicationModuleListener
    public void onFileDeleted(FileDeletedEvent event) {
        saveEntry(event.deletedBy(), null, event.organizationId(), AuditCategory.FILE,
                "FILE_DELETED", "FileMetadata", event.fileId().toString(),
                "Deleted file: " + event.originalFilename(), null, null, null, event.occurredAt());
    }

    @Transactional(readOnly = true)
    public Page<AuditLogDto> query(String category, UUID organizationId, UUID actorId, Pageable pageable) {
        Page<AuditLogEntity> page;
        if (organizationId != null) {
            page = auditRepository.findByOrganizationId(organizationId, pageable);
        } else if (actorId != null) {
            page = auditRepository.findByActorId(actorId, pageable);
        } else if (category != null && !category.isBlank()) {
            page = auditRepository.findByCategory(AuditCategory.valueOf(category.trim().toUpperCase()), pageable);
        } else {
            page = auditRepository.findAll(pageable);
        }
        return page.map(mapper::toDto);
    }

    private void saveEntry(UUID actorId, String actorEmail, UUID organizationId, AuditCategory category,
                           String action, String entityType, String entityId, String description,
                           String metadata, String ipAddress, String userAgent, Instant occurredAt) {
        AuditLogEntity entity = AuditLogEntity.create(
                actorId, actorEmail, organizationId, category, action, entityType, entityId,
                description, metadata, ipAddress, userAgent, MDC.get("correlationId"), occurredAt);
        auditRepository.save(entity);
    }
}
