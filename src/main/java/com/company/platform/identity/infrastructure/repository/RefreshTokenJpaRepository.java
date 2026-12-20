package com.company.platform.identity.infrastructure.repository;

import com.company.platform.identity.domain.entity.RefreshTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenJpaRepository extends JpaRepository<RefreshTokenEntity, UUID> {

    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);

    @Modifying
    @Query("update RefreshTokenEntity t set t.revoked = true, t.revokedAt = :now where t.tokenFamily = :family and t.revoked = false")
    int revokeFamily(@Param("family") UUID family, @Param("now") Instant now);

    @Modifying
    @Query("update RefreshTokenEntity t set t.revoked = true, t.revokedAt = :now where t.userId = :userId and t.revoked = false")
    int revokeAllForUser(@Param("userId") UUID userId, @Param("now") Instant now);
}
