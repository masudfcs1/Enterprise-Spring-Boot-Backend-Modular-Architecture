package com.company.platform.organization.infrastructure.repository;

import com.company.platform.organization.domain.entity.OrganizationEntity;
import com.company.platform.organization.domain.model.OrganizationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrganizationJpaRepository extends JpaRepository<OrganizationEntity, UUID> {

    boolean existsBySlugIgnoreCase(String slug);

    Optional<OrganizationEntity> findBySlugIgnoreCase(String slug);

    Page<OrganizationEntity> findByStatus(OrganizationStatus status, Pageable pageable);
}
