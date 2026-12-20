package com.company.platform.audit.infrastructure.repository;

import com.company.platform.audit.domain.entity.AuditLogEntity;
import com.company.platform.audit.domain.model.AuditCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogJpaRepository extends JpaRepository<AuditLogEntity, UUID> {

    Page<AuditLogEntity> findByCategory(AuditCategory category, Pageable pageable);

    Page<AuditLogEntity> findByOrganizationId(UUID organizationId, Pageable pageable);

    Page<AuditLogEntity> findByActorId(UUID actorId, Pageable pageable);
}
