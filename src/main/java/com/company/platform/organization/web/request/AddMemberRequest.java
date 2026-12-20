package com.company.platform.organization.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record AddMemberRequest(
        @NotNull UUID userId,
        @NotBlank @Pattern(regexp = "^(OWNER|ADMIN|MEMBER|VIEWER)$", message = "Role must be OWNER, ADMIN, MEMBER, or VIEWER") String role
) {
}
