package com.company.platform.user.web.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @Size(max = 150) String displayName,
        @Size(max = 1000) String bio,
        @Size(max = 500) String avatarUrl,
        @Size(max = 32) String phoneNumber,
        @Size(max = 120) String jobTitle,
        @Size(max = 120) String department,
        @Size(max = 64) String timezone,
        @Size(max = 16) String locale
) {
}
