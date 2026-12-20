package com.company.platform.organization.domain.entity;

import com.company.platform.organization.domain.model.MembershipStatus;
import com.company.platform.organization.domain.model.OrganizationRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "organization_members",
        uniqueConstraints = @UniqueConstraint(name = "uk_org_member_org_user", columnNames = {"organization_id", "user_id"})
)
public class OrganizationMemberEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private OrganizationEntity organization;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "role", nullable = false, columnDefinition = "organization_role")
    private OrganizationRole role = OrganizationRole.MEMBER;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "status", nullable = false, columnDefinition = "membership_status")
    private MembershipStatus status = MembershipStatus.ACTIVE;

    @Column(name = "invited_by")
    private UUID invitedBy;

    @Column(name = "joined_at", nullable = false)
    private Instant joinedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected OrganizationMemberEntity() {
    }

    public static OrganizationMemberEntity create(OrganizationEntity organization, UUID userId, OrganizationRole role, UUID invitedBy, Instant now) {
        OrganizationMemberEntity member = new OrganizationMemberEntity();
        member.id = UUID.randomUUID();
        member.organization = organization;
        member.userId = userId;
        member.role = role;
        member.status = MembershipStatus.ACTIVE;
        member.invitedBy = invitedBy;
        member.joinedAt = now;
        member.createdAt = now;
        member.updatedAt = now;
        return member;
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
        if (this.joinedAt == null) {
            this.joinedAt = now;
        }
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void changeRole(OrganizationRole newRole) {
        this.role = newRole;
    }

    public void reactivate(OrganizationRole role, UUID invitedBy, Instant now) {
        this.role = role;
        this.status = MembershipStatus.ACTIVE;
        this.invitedBy = invitedBy;
        this.joinedAt = now;
    }

    public void remove() {
        this.status = MembershipStatus.REMOVED;
    }

    public UUID getId() { return id; }
    public OrganizationEntity getOrganization() { return organization; }
    public UUID getUserId() { return userId; }
    public OrganizationRole getRole() { return role; }
    public MembershipStatus getStatus() { return status; }
    public UUID getInvitedBy() { return invitedBy; }
    public Instant getJoinedAt() { return joinedAt; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
