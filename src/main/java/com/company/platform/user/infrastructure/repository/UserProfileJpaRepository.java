package com.company.platform.user.infrastructure.repository;

import com.company.platform.user.domain.entity.UserProfileEntity;
import com.company.platform.user.domain.model.ProfileStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserProfileJpaRepository extends JpaRepository<UserProfileEntity, UUID> {

    @EntityGraph(attributePaths = {"settings"})
    Optional<UserProfileEntity> findWithSettingsByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    Page<UserProfileEntity> findByStatusAndDisplayNameContainingIgnoreCase(ProfileStatus status, String query, Pageable pageable);

    Page<UserProfileEntity> findByStatus(ProfileStatus status, Pageable pageable);
}
