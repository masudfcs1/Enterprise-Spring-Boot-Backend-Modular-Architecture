package com.company.platform.identity.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshTokenEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "token_hash", nullable = false, unique = true, length = 128)
    private String tokenHash;

    @Column(name = "token_family", nullable = false)
    private UUID tokenFamily;

    @Column(name = "device_info", length = 255)
    private String deviceInfo;

    @Column(name = "ip_address", length = 64)
    private String ipAddress;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked", nullable = false)
    private boolean revoked = false;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "replaced_by")
    private UUID replacedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected RefreshTokenEntity() {
    }

    public static RefreshTokenEntity create(UUID userId, String tokenHash, UUID tokenFamily, String deviceInfo, String ipAddress, Instant expiresAt, Instant now) {
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.id = UUID.randomUUID();
        entity.userId = userId;
        entity.tokenHash = tokenHash;
        entity.tokenFamily = tokenFamily;
        entity.deviceInfo = deviceInfo;
        entity.ipAddress = ipAddress;
        entity.expiresAt = expiresAt;
        entity.revoked = false;
        entity.createdAt = now;
        return entity;
    }

    public void revoke(Instant now, UUID replacementId) {
        this.revoked = true;
        this.revokedAt = now;
        this.replacedBy = replacementId;
    }

    public boolean isExpired(Instant now) {
        return !expiresAt.isAfter(now);
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public String getTokenHash() { return tokenHash; }
    public UUID getTokenFamily() { return tokenFamily; }
    public String getDeviceInfo() { return deviceInfo; }
    public String getIpAddress() { return ipAddress; }
    public Instant getExpiresAt() { return expiresAt; }
    public boolean isRevoked() { return revoked; }
    public Instant getRevokedAt() { return revokedAt; }
    public UUID getReplacedBy() { return replacedBy; }
    public Instant getCreatedAt() { return createdAt; }
}
