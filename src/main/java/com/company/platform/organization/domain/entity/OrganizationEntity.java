package com.company.platform.organization.domain.entity;

import com.company.platform.organization.domain.model.OrganizationStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "organizations")
public class OrganizationEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 120)
    private String slug;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "organization_status")
    private OrganizationStatus status = OrganizationStatus.ACTIVE;

    @Column(name = "owner_id", nullable = false)
    private UUID ownerId;

    @Version
    @Column(name = "version", nullable = false)
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OrganizationEntity() {
    }

    public static OrganizationEntity create(String name, String slug, String description, String logoUrl, UUID ownerId, Instant now) {
        OrganizationEntity org = new OrganizationEntity();
        org.id = UUID.randomUUID();
        org.name = name.trim();
        org.slug = slug.trim().toLowerCase();
        org.description = description;
        org.logoUrl = logoUrl;
        org.status = OrganizationStatus.ACTIVE;
        org.ownerId = ownerId;
        org.version = 0L;
        org.createdAt = now;
        org.updatedAt = now;
        return org;
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void updateDetails(String name, String description, String logoUrl) {
        this.name = name.trim();
        this.description = description;
        this.logoUrl = logoUrl;
    }

    public void archive() {
        this.status = OrganizationStatus.ARCHIVED;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getSlug() { return slug; }
    public String getDescription() { return description; }
    public String getLogoUrl() { return logoUrl; }
    public OrganizationStatus getStatus() { return status; }
    public UUID getOwnerId() { return ownerId; }
    public Long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
