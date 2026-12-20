package com.company.platform.identity.web.controller;

import com.company.platform.identity.api.IdentityFacade;
import com.company.platform.identity.api.dto.UserIdentityDto;
import com.company.platform.identity.application.command.LoginCommand;
import com.company.platform.identity.application.command.RegisterCommand;
import com.company.platform.identity.application.service.AuthApplicationService;
import com.company.platform.identity.web.mapper.AuthWebMapper;
import com.company.platform.identity.web.request.AssignRoleRequest;
import com.company.platform.identity.web.request.LoginRequest;
import com.company.platform.identity.web.request.LogoutRequest;
import com.company.platform.identity.web.request.PasswordResetConfirmRequest;
import com.company.platform.identity.web.request.PasswordResetRequest;
import com.company.platform.identity.web.request.RefreshTokenRequest;
import com.company.platform.identity.web.request.RegisterRequest;
import com.company.platform.identity.web.request.VerifyEmailRequest;
import com.company.platform.identity.web.response.AuthResponse;
import com.company.platform.identity.web.response.RegisterResponse;
import com.company.platform.shared.exception.ResourceNotFoundException;
import com.company.platform.shared.response.ApiResponse;
import com.company.platform.shared.security.AuthenticatedUser;
import com.company.platform.shared.security.CurrentUserProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication & Identity", description = "Registration, login, JWT rotation, logout, verification, password reset, and RBAC")
public class AuthController {

    private final AuthApplicationService authService;
    private final IdentityFacade identityFacade;
    private final CurrentUserProvider currentUserProvider;
    private final AuthWebMapper mapper;

    public AuthController(
            AuthApplicationService authService,
            IdentityFacade identityFacade,
            CurrentUserProvider currentUserProvider,
            AuthWebMapper mapper) {
        this.authService = authService;
        this.identityFacade = identityFacade;
        this.currentUserProvider = currentUserProvider;
        this.mapper = mapper;
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user account")
    public ResponseEntity<ApiResponse<RegisterResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UUID userId = authService.register(new RegisterCommand(
                request.email(), request.password(), request.firstName(), request.lastName()));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(new RegisterResponse(userId, "Registration successful. Please verify your email.")));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate and issue JWT access + refresh tokens")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        var pair = authService.login(new LoginCommand(
                request.email(),
                request.password(),
                request.deviceInfo(),
                extractClientIp(httpRequest),
                httpRequest.getHeader(HttpHeaders.USER_AGENT)
        ));
        return ApiResponse.ok(mapper.toResponse(pair));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate refresh token and issue a new JWT pair")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request, HttpServletRequest httpRequest) {
        var pair = authService.refresh(request.refreshToken(), request.deviceInfo(), extractClientIp(httpRequest));
        return ApiResponse.ok(mapper.toResponse(pair));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke refresh token family and sign out")
    public ApiResponse<Void> logout(@RequestBody(required = false) LogoutRequest request) {
        UUID actorId = currentUserProvider.getCurrentUser().map(AuthenticatedUser::userId).orElse(null);
        authService.logout(request != null ? request.refreshToken() : null, actorId);
        return ApiResponse.ok();
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify an account email using a one-time token")
    public ApiResponse<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        authService.verifyEmail(request.token());
        return ApiResponse.ok();
    }

    @PostMapping("/password-reset/request")
    @Operation(summary = "Request a password reset email")
    public ApiResponse<Void> requestPasswordReset(@Valid @RequestBody PasswordResetRequest request) {
        authService.requestPasswordReset(request.email());
        return ApiResponse.ok();
    }

    @PostMapping("/password-reset/confirm")
    @Operation(summary = "Complete password reset with token and new password")
    public ApiResponse<Void> confirmPasswordReset(@Valid @RequestBody PasswordResetConfirmRequest request) {
        authService.confirmPasswordReset(request.token(), request.newPassword());
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated identity")
    public ApiResponse<UserIdentityDto> me() {
        UUID userId = currentUserProvider.requireUserId();
        UserIdentityDto identity = identityFacade.findUserById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return ApiResponse.ok(identity);
    }

    @PostMapping("/users/{userId}/roles")
    @PreAuthorize("hasAuthority('identity:manage') or hasRole('ADMIN')")
    @Operation(summary = "Assign a role to a user account (Admin only)")
    public ApiResponse<Void> assignRole(@PathVariable UUID userId, @Valid @RequestBody AssignRoleRequest request) {
        authService.assignRole(userId, request.roleCode());
        return ApiResponse.ok();
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
