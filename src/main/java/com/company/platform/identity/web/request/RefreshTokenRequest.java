package com.company.platform.identity.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RefreshTokenRequest(
        @NotBlank String refreshToken,
        @Size(max = 255) String deviceInfo
) {
}
