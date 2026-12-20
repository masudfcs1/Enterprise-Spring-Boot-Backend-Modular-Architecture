package com.company.platform.organization.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateMemberRoleRequest(
        @NotBlank @Pattern(regexp = "^(OWNER|ADMIN|MEMBER|VIEWER)$", message = "Role must be OWNER, ADMIN, MEMBER, or VIEWER") String role
) {
}
