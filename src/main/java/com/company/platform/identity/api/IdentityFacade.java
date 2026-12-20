package com.company.platform.identity.api;

import com.company.platform.identity.api.dto.UserIdentityDto;

import java.util.Optional;
import java.util.UUID;

public interface IdentityFacade {
    Optional<UserIdentityDto> findUserById(UUID userId);

    Optional<UserIdentityDto> findUserByEmail(String email);

    boolean existsById(UUID userId);
}
