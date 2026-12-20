package com.company.platform.identity.web.response;

import java.util.Set;
import java.util.UUID;

public record AuthResponse(
        String tokenType,
        String accessToken,
        String refreshToken,
        long expiresInSeconds,
        UUID userId,
        String email,
        Set<String> roles,
        Set<String> permissions
) {
}
