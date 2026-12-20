package com.company.platform.audit.domain.entity;

import com.company.platform.audit.domain.model.AuditCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "audit_logs")
public class AuditLogEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "actor_id", updatable = false)
    private UUID actorId;

    @Column(name = "actor_email", length = 255, updatable = false)
    private String actorEmail;

    @Column(name = "organization_id", updatable = false)
    private UUID organizationId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "category", nullable = false, updatable = false, columnDefinition = "audit_category")
    private AuditCategory category;

    @Column(name = "action", nullable = false, length = 128, updatable = false)
    private String action;

    @Column(name = "entity_type", nullable = false, length = 128, updatable = false)
    private String entityType;

    @Column(name = "entity_id", length = 128, updatable = false)
    private String entityId;

    @Column(name = "description", nullable = false, length = 1000, updatable = false)
    private String description;

    @Column(name = "metadata", columnDefinition = "TEXT", updatable = false)
    private String metadata;

    @Column(name = "ip_address", length = 64, updatable = false)
    private String ipAddress;

    @Column(name = "user_agent", length = 500, updatable = false)
    private String userAgent;

    @Column(name = "correlation_id", length = 128, updatable = false)
    private String correlationId;

    @Column(name = "occurred_at", nullable = false, updatable = false)
    private Instant occurredAt;

    protected AuditLogEntity() {
    }

    public static AuditLogEntity create(UUID actorId, String actorEmail, UUID organizationId, AuditCategory category,
                                        String action, String entityType, String entityId, String description,
                                        String metadata, String ipAddress, String userAgent, String correlationId,
                                        Instant occurredAt) {
        AuditLogEntity entity = new AuditLogEntity();
        entity.id = UUID.randomUUID();
        entity.actorId = actorId;
        entity.actorEmail = actorEmail;
        entity.organizationId = organizationId;
        entity.category = category;
        entity.action = action;
        entity.entityType = entityType;
        entity.entityId = entityId;
        entity.description = description;
        entity.metadata = metadata;
        entity.ipAddress = ipAddress;
        entity.userAgent = userAgent;
        entity.correlationId = correlationId;
        entity.occurredAt = occurredAt != null ? occurredAt : Instant.now();
        return entity;
    }

    @PrePersist
    void onCreate() {
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.occurredAt == null) {
            this.occurredAt = Instant.now();
        }
    }

    public UUID getId() { return id; }
    public UUID getActorId() { return actorId; }
    public String getActorEmail() { return actorEmail; }
    public UUID getOrganizationId() { return organizationId; }
    public AuditCategory getCategory() { return category; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
    public String getDescription() { return description; }
    public String getMetadata() { return metadata; }
    public String getIpAddress() { return ipAddress; }
    public String getUserAgent() { return userAgent; }
    public String getCorrelationId() { return correlationId; }
    public Instant getOccurredAt() { return occurredAt; }
}
