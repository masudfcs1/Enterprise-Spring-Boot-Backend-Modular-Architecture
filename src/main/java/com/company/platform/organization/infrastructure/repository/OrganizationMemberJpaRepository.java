package com.company.platform.organization.infrastructure.repository;

import com.company.platform.organization.domain.entity.OrganizationMemberEntity;
import com.company.platform.organization.domain.model.MembershipStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationMemberJpaRepository extends JpaRepository<OrganizationMemberEntity, UUID> {

    Optional<OrganizationMemberEntity> findByOrganizationIdAndUserId(UUID organizationId, UUID userId);

    Optional<OrganizationMemberEntity> findByOrganizationIdAndUserIdAndStatus(UUID organizationId, UUID userId, MembershipStatus status);

    Page<OrganizationMemberEntity> findByOrganizationIdAndStatus(UUID organizationId, MembershipStatus status, Pageable pageable);

    boolean existsByOrganizationIdAndUserIdAndStatus(UUID organizationId, UUID userId, MembershipStatus status);
}
