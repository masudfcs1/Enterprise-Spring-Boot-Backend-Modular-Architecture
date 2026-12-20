package com.company.platform.user.application.service;

import com.company.platform.identity.domain.event.UserRegisteredEvent;
import com.company.platform.shared.config.CacheConfig;
import com.company.platform.shared.exception.ResourceNotFoundException;
import com.company.platform.user.api.UserFacade;
import com.company.platform.user.api.dto.UserProfileDto;
import com.company.platform.user.domain.entity.UserProfileEntity;
import com.company.platform.user.domain.entity.UserSettingsEntity;
import com.company.platform.user.domain.model.ProfileStatus;
import com.company.platform.user.infrastructure.repository.UserProfileJpaRepository;
import com.company.platform.user.web.mapper.UserWebMapper;
import com.company.platform.user.web.request.UpdateProfileRequest;
import com.company.platform.user.web.request.UpdateSettingsRequest;
import com.company.platform.user.web.response.UserSettingsResponse;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserApplicationService implements UserFacade {

    private final UserProfileJpaRepository profileRepository;
    private final UserWebMapper mapper;
    private final Clock clock;

    public UserApplicationService(UserProfileJpaRepository profileRepository, UserWebMapper mapper, Clock clock) {
        this.profileRepository = profileRepository;
        this.mapper = mapper;
        this.clock = clock;
    }

    @ApplicationModuleListener
    public void onUserRegistered(UserRegisteredEvent event) {
        if (!profileRepository.existsByUserId(event.userId())) {
            UserProfileEntity profile = UserProfileEntity.create(
                    event.userId(), event.firstName(), event.lastName(), clock.instant());
            profileRepository.save(profile);
        }
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(cacheNames = CacheConfig.CACHE_USER_PROFILES, key = "#userId")
    public Optional<UserProfileDto> findProfileByUserId(UUID userId) {
        return profileRepository.findWithSettingsByUserId(userId).map(mapper::toDto);
    }

    @Transactional(readOnly = true)
    public UserProfileDto getProfile(UUID userId) {
        return profileRepository.findWithSettingsByUserId(userId)
                .map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));
    }

    @Transactional(readOnly = true)
    public Page<UserProfileDto> listProfiles(String search, Pageable pageable) {
        Page<UserProfileEntity> page = (search != null && !search.isBlank())
                ? profileRepository.findByStatusAndDisplayNameContainingIgnoreCase(ProfileStatus.ACTIVE, search.trim(), pageable)
                : profileRepository.findByStatus(ProfileStatus.ACTIVE, pageable);
        return page.map(mapper::toDto);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.CACHE_USER_PROFILES, key = "#userId")
    public UserProfileDto updateProfile(UUID userId, UpdateProfileRequest request) {
        UserProfileEntity profile = profileRepository.findWithSettingsByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));
        profile.updateProfile(
                request.firstName(), request.lastName(), request.displayName(), request.bio(),
                request.avatarUrl(), request.phoneNumber(), request.jobTitle(), request.department(),
                request.timezone(), request.locale());
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public UserSettingsResponse getSettings(UUID userId) {
        UserProfileEntity profile = profileRepository.findWithSettingsByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));
        return mapper.toSettingsResponse(profile.getSettings());
    }

    @Transactional
    public UserSettingsResponse updateSettings(UUID userId, UpdateSettingsRequest request) {
        UserProfileEntity profile = profileRepository.findWithSettingsByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));
        UserSettingsEntity settings = profile.getSettings();
        settings.update(
                request.theme(), request.language(), request.emailNotificationsEnabled(),
                request.pushNotificationsEnabled(), request.marketingOptIn(), request.twoFactorEnabled());
        profileRepository.save(profile);
        return mapper.toSettingsResponse(settings);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheConfig.CACHE_USER_PROFILES, key = "#userId")
    public void archiveProfile(UUID userId) {
        UserProfileEntity profile = profileRepository.findWithSettingsByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", userId));
        profile.archive();
        profileRepository.save(profile);
    }
}
