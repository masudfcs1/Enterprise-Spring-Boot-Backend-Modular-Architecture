package com.company.platform.identity.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AssignRoleRequest(@NotBlank @Size(max = 64) String roleCode) {
}
