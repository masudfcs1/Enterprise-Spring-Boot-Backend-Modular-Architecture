package com.company.platform.identity.web.response;

import java.util.UUID;

public record RegisterResponse(UUID userId, String message) {
}
