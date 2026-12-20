package com.company.platform.identity.application.service;

import com.company.platform.identity.api.IdentityFacade;
import com.company.platform.identity.api.dto.UserIdentityDto;
import com.company.platform.identity.domain.entity.PermissionEntity;
import com.company.platform.identity.domain.entity.RoleEntity;
import com.company.platform.identity.domain.entity.UserEntity;
import com.company.platform.identity.infrastructure.repository.UserJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class IdentityFacadeImpl implements IdentityFacade {

    private final UserJpaRepository userRepository;

    public IdentityFacadeImpl(UserJpaRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<UserIdentityDto> findUserById(UUID userId) {
        return userRepository.findWithRolesById(userId).map(this::toDto);
    }

    @Override
    public Optional<UserIdentityDto> findUserByEmail(String email) {
        return userRepository.findWithRolesByEmailIgnoreCase(email).map(this::toDto);
    }

    @Override
    public boolean existsById(UUID userId) {
        return userRepository.existsById(userId);
    }

    private UserIdentityDto toDto(UserEntity user) {
        Set<String> roles = user.getRoles().stream()
                .map(RoleEntity::getCode)
                .collect(Collectors.toUnmodifiableSet());
        Set<String> permissions = user.getRoles().stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(PermissionEntity::getCode)
                .collect(Collectors.toUnmodifiableSet());
        return new UserIdentityDto(
                user.getId(),
                user.getEmail(),
                user.getStatus().name(),
                user.isEmailVerified(),
                roles,
                permissions,
                user.getCreatedAt()
        );
    }
}
