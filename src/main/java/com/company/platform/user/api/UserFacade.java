package com.company.platform.user.api;

import com.company.platform.user.api.dto.UserProfileDto;

import java.util.Optional;
import java.util.UUID;

public interface UserFacade {
    Optional<UserProfileDto> findProfileByUserId(UUID userId);
}
