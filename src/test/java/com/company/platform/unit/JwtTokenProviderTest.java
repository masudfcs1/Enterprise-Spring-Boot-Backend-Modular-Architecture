package com.company.platform.unit;

import com.company.platform.shared.security.AuthenticatedUser;
import com.company.platform.shared.security.JwtProperties;
import com.company.platform.shared.security.JwtTokenProvider;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtTokenProviderTest {

    private static final String TEST_SECRET = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef0123456789abcdef".getBytes());

    @Test
    void generatesAndParsesValidAccessToken() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC);
        JwtProperties props = new JwtProperties(TEST_SECRET, "enterprise-platform", 900, 604800);
        JwtTokenProvider provider = new JwtTokenProvider(props, clock);

        UUID userId = UUID.randomUUID();
        String token = provider.generateAccessToken(
                userId, "alice@company.com", Set.of("ROLE_USER"), Set.of("user:read", "org:write"));

        AuthenticatedUser parsed = provider.parseAccessToken(token);
        assertThat(parsed.userId()).isEqualTo(userId);
        assertThat(parsed.email()).isEqualTo("alice@company.com");
        assertThat(parsed.roles()).containsExactly("ROLE_USER");
        assertThat(parsed.permissions()).containsExactlyInAnyOrder("user:read", "org:write");
    }

    @Test
    void rejectsTokenWithDifferentIssuer() {
        Clock clock = Clock.fixed(Instant.parse("2026-12-20T12:00:00Z"), ZoneOffset.UTC);
        JwtTokenProvider issuerA = new JwtTokenProvider(new JwtProperties(TEST_SECRET, "issuer-a", 900, 604800), clock);
        JwtTokenProvider issuerB = new JwtTokenProvider(new JwtProperties(TEST_SECRET, "issuer-b", 900, 604800), clock);

        String token = issuerA.generateAccessToken(UUID.randomUUID(), "alice@company.com", Set.of("ROLE_USER"), Set.of());
        assertThatThrownBy(() -> issuerB.parseAccessToken(token)).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsShortSecretKey() {
        Clock clock = Clock.systemUTC();
        String shortSecret = Base64.getEncoder().encodeToString("too-short".getBytes());
        assertThatThrownBy(() -> new JwtTokenProvider(new JwtProperties(shortSecret, "enterprise-platform", 900, 604800), clock))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
