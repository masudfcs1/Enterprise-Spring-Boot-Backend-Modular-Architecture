package com.company.platform.shared.security;

import com.company.platform.shared.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class CurrentUserProvider {

    public Optional<AuthenticatedUser> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser principal)) {
            return Optional.empty();
        }
        return Optional.of(principal);
    }

    public AuthenticatedUser requireCurrentUser() {
        return getCurrentUser().orElseThrow(() -> new UnauthorizedException("AUTHENTICATION_REQUIRED", "Authentication is required"));
    }

    public UUID requireUserId() {
        return requireCurrentUser().userId();
    }
}
