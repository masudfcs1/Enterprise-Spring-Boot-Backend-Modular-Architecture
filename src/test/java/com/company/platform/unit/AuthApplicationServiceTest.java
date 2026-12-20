package com.company.platform.unit;

import com.company.platform.identity.application.command.LoginCommand;
import com.company.platform.identity.application.command.RegisterCommand;
import com.company.platform.identity.application.service.AuthApplicationService;
import com.company.platform.identity.domain.entity.RefreshTokenEntity;
import com.company.platform.identity.domain.entity.RoleEntity;
import com.company.platform.identity.domain.entity.UserEntity;
import com.company.platform.identity.domain.event.UserRegisteredEvent;
import com.company.platform.identity.domain.service.TokenCrypto;
import com.company.platform.identity.infrastructure.repository.EmailVerificationTokenJpaRepository;
import com.company.platform.identity.infrastructure.repository.PasswordResetTokenJpaRepository;
import com.company.platform.identity.infrastructure.repository.RefreshTokenJpaRepository;
import com.company.platform.identity.infrastructure.repository.RoleJpaRepository;
import com.company.platform.identity.infrastructure.repository.UserJpaRepository;
import com.company.platform.shared.exception.ConflictException;
import com.company.platform.shared.exception.UnauthorizedException;
import com.company.platform.shared.observability.MetricsService;
import com.company.platform.shared.security.JwtTokenProvider;
import com.company.platform.shared.security.RoleConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthApplicationServiceTest {

    @Mock private UserJpaRepository userRepository;
    @Mock private RoleJpaRepository roleRepository;
    @Mock private RefreshTokenJpaRepository refreshTokenRepository;
    @Mock private EmailVerificationTokenJpaRepository emailVerificationTokenRepository;
    @Mock private PasswordResetTokenJpaRepository passwordResetTokenRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private MetricsService metricsService;

    private final Clock clock = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC);
    private AuthApplicationService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthApplicationService(
                userRepository, roleRepository, refreshTokenRepository,
                emailVerificationTokenRepository, passwordResetTokenRepository,
                passwordEncoder, jwtTokenProvider, eventPublisher, metricsService,
                clock, 24, 60);
    }

    @Test
    void registerCreatesUserAndPublishesDomainEvent() {
        RoleEntity userRole = new RoleEntity(UUID.randomUUID(), RoleConstants.ROLE_USER, "User", "Standard", true, clock.instant());
        when(userRepository.existsByEmailIgnoreCase("alice@company.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPassword123!")).thenReturn("hashed");
        when(roleRepository.findByCode(RoleConstants.ROLE_USER)).thenReturn(Optional.of(userRole));

        UUID userId = authService.register(new RegisterCommand("Alice@Company.com", "StrongPassword123!", "Alice", "Smith"));

        assertThat(userId).isNotNull();
        verify(userRepository).save(any(UserEntity.class));
        verify(emailVerificationTokenRepository).save(any());

        ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
        verify(eventPublisher).publishEvent(eventCaptor.capture());
        assertThat(eventCaptor.getValue()).isInstanceOf(UserRegisteredEvent.class);
    }

    @Test
    void registerRejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("alice@company.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(new RegisterCommand("alice@company.com", "StrongPassword123!", "Alice", "Smith")))
                .isInstanceOf(ConflictException.class);
    }

    @Test
    void refreshReuseDetectionRevokesTokenFamily() {
        UUID familyId = UUID.randomUUID();
        String rawToken = "replayed-refresh-token";
        RefreshTokenEntity revokedToken = RefreshTokenEntity.create(
                UUID.randomUUID(), TokenCrypto.sha256Hex(rawToken), familyId,
                "browser", "127.0.0.1", clock.instant().plusSeconds(3600), clock.instant());
        revokedToken.revoke(clock.instant(), UUID.randomUUID());

        when(refreshTokenRepository.findByTokenHash(TokenCrypto.sha256Hex(rawToken)))
                .thenReturn(Optional.of(revokedToken));

        assertThatThrownBy(() -> authService.refresh(rawToken, "browser", "127.0.0.1"))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessageContaining("revoked");
        verify(refreshTokenRepository).revokeFamily(familyId, clock.instant());
    }

    @Test
    void loginFailsWithInvalidPassword() {
        UserEntity user = UserEntity.create("alice@company.com", "hashed", clock.instant());
        when(userRepository.findWithRolesByEmailIgnoreCase("alice@company.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPassword!", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginCommand("alice@company.com", "WrongPassword!", "web", "127.0.0.1", "JUnit")))
                .isInstanceOf(UnauthorizedException.class);
        assertThat(user.getFailedLoginAttempts()).isEqualTo(1);
    }
}
