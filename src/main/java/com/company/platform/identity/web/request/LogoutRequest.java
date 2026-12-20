package com.company.platform.identity.web.request;

import jakarta.validation.constraints.Size;

public record LogoutRequest(@Size(max = 512) String refreshToken) {
}
