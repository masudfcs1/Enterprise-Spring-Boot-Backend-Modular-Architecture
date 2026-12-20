package com.company.platform.user.web.controller;

import com.company.platform.shared.pagination.PageRequestParams;
import com.company.platform.shared.pagination.PageResponse;
import com.company.platform.shared.response.ApiResponse;
import com.company.platform.shared.security.CurrentUserProvider;
import com.company.platform.user.api.dto.UserProfileDto;
import com.company.platform.user.application.service.UserApplicationService;
import com.company.platform.user.web.request.UpdateProfileRequest;
import com.company.platform.user.web.request.UpdateSettingsRequest;
import com.company.platform.user.web.response.UserSettingsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "User profile management, account settings, and lifecycle")
public class UserController {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "displayName", "firstName", "lastName");

    private final UserApplicationService userService;
    private final CurrentUserProvider currentUserProvider;

    public UserController(UserApplicationService userService, CurrentUserProvider currentUserProvider) {
        this.userService = userService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/me")
    @Operation(summary = "Get the current user's profile")
    public ApiResponse<UserProfileDto> getMyProfile() {
        return ApiResponse.ok(userService.getProfile(currentUserProvider.requireUserId()));
    }

    @PutMapping("/me")
    @Operation(summary = "Update the current user's profile")
    public ApiResponse<UserProfileDto> updateMyProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok(userService.updateProfile(currentUserProvider.requireUserId(), request));
    }

    @GetMapping("/me/settings")
    @Operation(summary = "Get the current user's account settings")
    public ApiResponse<UserSettingsResponse> getMySettings() {
        return ApiResponse.ok(userService.getSettings(currentUserProvider.requireUserId()));
    }

    @PutMapping("/me/settings")
    @Operation(summary = "Update the current user's account settings")
    public ApiResponse<UserSettingsResponse> updateMySettings(@Valid @RequestBody UpdateSettingsRequest request) {
        return ApiResponse.ok(userService.updateSettings(currentUserProvider.requireUserId(), request));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('user:read') or hasRole('ADMIN')")
    @Operation(summary = "Get a user profile by userId")
    public ApiResponse<UserProfileDto> getProfile(@PathVariable UUID userId) {
        return ApiResponse.ok(userService.getProfile(userId));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('user:read') or hasRole('ADMIN')")
    @Operation(summary = "List active user profiles with pagination and search")
    public ApiResponse<PageResponse<UserProfileDto>> listProfiles(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {
        Pageable pageable = PageRequestParams.toPageable(page, size, sortBy, direction, ALLOWED_SORT_FIELDS, "createdAt");
        return ApiResponse.ok(PageResponse.from(userService.listProfiles(search, pageable)));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Archive a user profile (Admin only)")
    public ApiResponse<Void> archiveProfile(@PathVariable UUID userId) {
        userService.archiveProfile(userId);
        return ApiResponse.ok();
    }
}
