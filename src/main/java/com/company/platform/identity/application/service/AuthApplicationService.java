package com.company.platform.identity.application.service;

import com.company.platform.identity.application.command.LoginCommand;
import com.company.platform.identity.application.command.RegisterCommand;
import com.company.platform.identity.domain.entity.EmailVerificationTokenEntity;
import com.company.platform.identity.domain.entity.PasswordResetTokenEntity;
import com.company.platform.identity.domain.entity.PermissionEntity;
import com.company.platform.identity.domain.entity.RefreshTokenEntity;
import com.company.platform.identity.domain.entity.RoleEntity;
import com.company.platform.identity.domain.entity.UserEntity;
import com.company.platform.identity.domain.event.EmailVerifiedEvent;
import com.company.platform.identity.domain.event.PasswordResetRequestedEvent;
import com.company.platform.identity.domain.event.UserAuthenticatedEvent;
import com.company.platform.identity.domain.event.UserLoggedOutEvent;
import com.company.platform.identity.domain.event.UserRegisteredEvent;
import com.company.platform.identity.domain.model.UserStatus;
import com.company.platform.identity.domain.service.TokenCrypto;
import com.company.platform.identity.infrastructure.repository.EmailVerificationTokenJpaRepository;
import com.company.platform.identity.infrastructure.repository.PasswordResetTokenJpaRepository;
import com.company.platform.identity.infrastructure.repository.RefreshTokenJpaRepository;
import com.company.platform.identity.infrastructure.repository.RoleJpaRepository;
import com.company.platform.identity.infrastructure.repository.UserJpaRepository;
import com.company.platform.shared.exception.BusinessRuleException;
import com.company.platform.shared.exception.ConflictException;
import com.company.platform.shared.exception.ResourceNotFoundException;
import com.company.platform.shared.exception.UnauthorizedException;
import com.company.platform.shared.observability.MetricsService;
import com.company.platform.shared.security.JwtTokenProvider;
import com.company.platform.shared.security.RoleConstants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthApplicationService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final UserJpaRepository userRepository;
    private final RoleJpaRepository roleRepository;
    private final RefreshTokenJpaRepository refreshTokenRepository;
    private final EmailVerificationTokenJpaRepository emailVerificationTokenRepository;
    private final PasswordResetTokenJpaRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final ApplicationEventPublisher eventPublisher;
    private final MetricsService metricsService;
    private final Clock clock;
    private final long verificationTtlHours;
    private final long resetTtlMinutes;

    public AuthApplicationService(
            UserJpaRepository userRepository,
            RoleJpaRepository roleRepository,
            RefreshTokenJpaRepository refreshTokenRepository,
            EmailVerificationTokenJpaRepository emailVerificationTokenRepository,
            PasswordResetTokenJpaRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider,
            ApplicationEventPublisher eventPublisher,
            MetricsService metricsService,
            Clock clock,
            @Value("${app.security.email-verification-ttl-hours:24}") long verificationTtlHours,
            @Value("${app.security.password-reset-ttl-minutes:60}") long resetTtlMinutes) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.eventPublisher = eventPublisher;
        this.metricsService = metricsService;
        this.clock = clock;
        this.verificationTtlHours = verificationTtlHours;
        this.resetTtlMinutes = resetTtlMinutes;
    }

    public record TokenPair(String accessToken, String refreshToken, long expiresInSeconds, UUID userId, String email, Set<String> roles, Set<String> permissions) {}

    @Transactional
    public UUID register(RegisterCommand command) {
        String normalizedEmail = command.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("EMAIL_ALREADY_REGISTERED", "An account with this email already exists");
        }

        Instant now = clock.instant();
        UserEntity user = UserEntity.create(normalizedEmail, passwordEncoder.encode(command.password()), now);

        RoleEntity defaultRole = roleRepository.findByCode(RoleConstants.ROLE_USER)
                .orElseThrow(() -> new IllegalStateException("Baseline ROLE_USER not seeded. Run Prisma migrations."));
        user.assignRole(defaultRole);
        userRepository.save(user);

        String rawVerificationToken = TokenCrypto.generateOpaqueToken(32);
        EmailVerificationTokenEntity verificationToken = EmailVerificationTokenEntity.create(
                user.getId(),
                TokenCrypto.sha256Hex(rawVerificationToken),
                now.plus(Duration.ofHours(verificationTtlHours)),
                now
        );
        emailVerificationTokenRepository.save(verificationToken);

        eventPublisher.publishEvent(new UserRegisteredEvent(
                user.getId(),
                user.getEmail(),
                command.firstName().trim(),
                command.lastName().trim(),
                rawVerificationToken,
                now
        ));

        metricsService.increment("platform.auth.registrations");
        return user.getId();
    }

    @Transactional
    public TokenPair login(LoginCommand command) {
        Instant now = clock.instant();
        UserEntity user = userRepository.findWithRolesByEmailIgnoreCase(command.email().trim())
                .orElseThrow(() -> new UnauthorizedException("INVALID_CREDENTIALS", "Invalid email or password"));

        if (user.getStatus() == UserStatus.SUSPENDED || user.getStatus() == UserStatus.DEACTIVATED) {
            throw new UnauthorizedException("ACCOUNT_DISABLED", "This account is not active");
        }

        if (user.isLocked(now)) {
            throw new UnauthorizedException("ACCOUNT_LOCKED", "Account temporarily locked due to repeated failed attempts");
        }

        if (!passwordEncoder.matches(command.password(), user.getPasswordHash())) {
            user.recordFailedLogin(MAX_FAILED_ATTEMPTS, now.plus(LOCK_DURATION));
            userRepository.save(user);
            metricsService.increment("platform.auth.logins", "result", "failure");
            throw new UnauthorizedException("INVALID_CREDENTIALS", "Invalid email or password");
        }

        user.recordSuccessfulLogin(now);
        userRepository.save(user);

        TokenPair pair = issueTokenPair(user, UUID.randomUUID(), command.deviceInfo(), command.ipAddress(), now);
        eventPublisher.publishEvent(new UserAuthenticatedEvent(
                user.getId(), user.getEmail(), command.ipAddress(), command.userAgent(), now));
        metricsService.increment("platform.auth.logins", "result", "success");
        return pair;
    }

    @Transactional
    public TokenPair refresh(String rawRefreshToken, String deviceInfo, String ipAddress) {
        Instant now = clock.instant();
        String hash = TokenCrypto.sha256Hex(rawRefreshToken);
        RefreshTokenEntity existing = refreshTokenRepository.findByTokenHash(hash)
                .orElseThrow(() -> new UnauthorizedException("INVALID_REFRESH_TOKEN", "Invalid refresh token"));

        // Reuse detection: if a previously rotated/revoked token is replayed, revoke the entire token family.
        if (existing.isRevoked()) {
            refreshTokenRepository.revokeFamily(existing.getTokenFamily(), now);
            metricsService.increment("platform.auth.refresh_reuse_detected");
            throw new UnauthorizedException("REFRESH_TOKEN_REUSED", "Refresh token has been revoked; session terminated");
        }

        if (existing.isExpired(now)) {
            existing.revoke(now, null);
            refreshTokenRepository.save(existing);
            throw new UnauthorizedException("REFRESH_TOKEN_EXPIRED", "Refresh token has expired");
        }

        UserEntity user = userRepository.findWithRolesById(existing.getUserId())
                .orElseThrow(() -> new UnauthorizedException("USER_NOT_FOUND", "User account no longer exists"));

        if (user.getStatus() == UserStatus.SUSPENDED || user.getStatus() == UserStatus.DEACTIVATED) {
            refreshTokenRepository.revokeAllForUser(user.getId(), now);
            throw new UnauthorizedException("ACCOUNT_DISABLED", "This account is not active");
        }

        String newRawRefresh = TokenCrypto.generateOpaqueToken(48);
        RefreshTokenEntity replacement = RefreshTokenEntity.create(
                user.getId(),
                TokenCrypto.sha256Hex(newRawRefresh),
                existing.getTokenFamily(),
                deviceInfo,
                ipAddress,
                now.plusSeconds(jwtTokenProvider.getRefreshTokenTtlSeconds()),
                now
        );
        refreshTokenRepository.save(replacement);
        existing.revoke(now, replacement.getId());
        refreshTokenRepository.save(existing);

        Set<String> roles = extractRoles(user);
        Set<String> permissions = extractPermissions(user);
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roles, permissions);
        metricsService.increment("platform.auth.token_refreshes");
        return new TokenPair(accessToken, newRawRefresh, jwtTokenProvider.getAccessTokenTtlSeconds(), user.getId(), user.getEmail(), roles, permissions);
    }

    @Transactional
    public void logout(String rawRefreshToken, UUID actorUserId) {
        Instant now = clock.instant();
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenRepository.findByTokenHash(TokenCrypto.sha256Hex(rawRefreshToken))
                    .ifPresent(token -> {
                        refreshTokenRepository.revokeFamily(token.getTokenFamily(), now);
                        userRepository.findById(token.getUserId()).ifPresent(user ->
                                eventPublisher.publishEvent(new UserLoggedOutEvent(user.getId(), user.getEmail(), now)));
                    });
            return;
        }
        if (actorUserId != null) {
            refreshTokenRepository.revokeAllForUser(actorUserId, now);
            userRepository.findById(actorUserId).ifPresent(user ->
                    eventPublisher.publishEvent(new UserLoggedOutEvent(user.getId(), user.getEmail(), now)));
        }
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        Instant now = clock.instant();
        EmailVerificationTokenEntity token = emailVerificationTokenRepository
                .findByTokenHash(TokenCrypto.sha256Hex(rawToken))
                .orElseThrow(() -> new BusinessRuleException("INVALID_VERIFICATION_TOKEN", "Invalid email verification token"));

        if (!token.isUsable(now)) {
            throw new BusinessRuleException("VERIFICATION_TOKEN_EXPIRED", "Email verification token is expired or already used");
        }

        UserEntity user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", token.getUserId()));
        user.markEmailVerified(now);
        token.markUsed(now);
        userRepository.save(user);
        emailVerificationTokenRepository.save(token);

        eventPublisher.publishEvent(new EmailVerifiedEvent(user.getId(), user.getEmail(), now));
    }

    @Transactional
    public void requestPasswordReset(String email) {
        Instant now = clock.instant();
        // Always succeed silently to prevent email enumeration attacks.
        userRepository.findWithRolesByEmailIgnoreCase(email.trim()).ifPresent(user -> {
            String rawToken = TokenCrypto.generateOpaqueToken(32);
            Instant expiresAt = now.plus(Duration.ofMinutes(resetTtlMinutes));
            PasswordResetTokenEntity entity = PasswordResetTokenEntity.create(
                    user.getId(), TokenCrypto.sha256Hex(rawToken), expiresAt, now);
            passwordResetTokenRepository.save(entity);
            eventPublisher.publishEvent(new PasswordResetRequestedEvent(
                    user.getId(), user.getEmail(), rawToken, expiresAt, now));
        });
    }

    @Transactional
    public void confirmPasswordReset(String rawToken, String newPassword) {
        Instant now = clock.instant();
        PasswordResetTokenEntity token = passwordResetTokenRepository
                .findByTokenHash(TokenCrypto.sha256Hex(rawToken))
                .orElseThrow(() -> new BusinessRuleException("INVALID_RESET_TOKEN", "Invalid password reset token"));

        if (!token.isUsable(now)) {
            throw new BusinessRuleException("RESET_TOKEN_EXPIRED", "Password reset token is expired or already used");
        }

        UserEntity user = userRepository.findById(token.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", token.getUserId()));
        user.updatePassword(passwordEncoder.encode(newPassword));
        token.markUsed(now);
        userRepository.save(user);
        passwordResetTokenRepository.save(token);
        refreshTokenRepository.revokeAllForUser(user.getId(), now);
    }

    @Transactional
    public void assignRole(UUID userId, String roleCode) {
        UserEntity user = userRepository.findWithRolesById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        RoleEntity role = roleRepository.findByCode(roleCode)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleCode));
        user.assignRole(role);
        userRepository.save(user);
    }

    private TokenPair issueTokenPair(UserEntity user, UUID family, String deviceInfo, String ipAddress, Instant now) {
        Set<String> roles = extractRoles(user);
        Set<String> permissions = extractPermissions(user);
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roles, permissions);
        String rawRefreshToken = TokenCrypto.generateOpaqueToken(48);

        RefreshTokenEntity refreshEntity = RefreshTokenEntity.create(
                user.getId(),
                TokenCrypto.sha256Hex(rawRefreshToken),
                family,
                deviceInfo,
                ipAddress,
                now.plusSeconds(jwtTokenProvider.getRefreshTokenTtlSeconds()),
                now
        );
        refreshTokenRepository.save(refreshEntity);
        return new TokenPair(accessToken, rawRefreshToken, jwtTokenProvider.getAccessTokenTtlSeconds(), user.getId(), user.getEmail(), roles, permissions);
    }

    private Set<String> extractRoles(UserEntity user) {
        return user.getRoles().stream()
                .map(RoleEntity::getCode)
                .collect(Collectors.toUnmodifiableSet());
    }

    private Set<String> extractPermissions(UserEntity user) {
        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(PermissionEntity::getCode)
                .collect(Collectors.toUnmodifiableSet());
    }
}
