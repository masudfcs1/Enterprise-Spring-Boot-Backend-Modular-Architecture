package com.company.platform.shared.security;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.security.jwt")
public record JwtProperties(
        @NotBlank(message = "JWT secret must be configured via JWT_SECRET environment variable")
        String secret,
        @NotBlank
        String issuer,
        @Min(60)
        long accessTokenTtlSeconds,
        @Min(300)
        long refreshTokenTtlSeconds
) {
}
