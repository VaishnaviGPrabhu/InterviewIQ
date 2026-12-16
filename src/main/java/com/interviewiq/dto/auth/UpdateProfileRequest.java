package com.interviewiq.dto.auth;

import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters")
        String fullName,

        @NotNull(message = "Target role is required")
        Role targetRole,

        @NotNull(message = "Preferred difficulty is required")
        Difficulty preferredDifficulty
) {
}
