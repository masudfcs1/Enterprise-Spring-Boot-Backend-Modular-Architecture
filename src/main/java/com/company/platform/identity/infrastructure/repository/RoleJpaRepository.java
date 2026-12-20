package com.company.platform.identity.infrastructure.repository;

import com.company.platform.identity.domain.entity.RoleEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoleJpaRepository extends JpaRepository<RoleEntity, UUID> {

    @EntityGraph(attributePaths = {"permissions"})
    Optional<RoleEntity> findByCode(String code);
}
