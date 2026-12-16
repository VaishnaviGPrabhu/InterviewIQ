package com.interviewiq.dto.auth;

import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Role;

import java.time.LocalDateTime;

public record UserProfileResponse(
        Long id,
        String fullName,
        String email,
        Role targetRole,
        String targetRoleLabel,
        Difficulty preferredDifficulty,
        String preferredDifficultyLabel,
        LocalDateTime createdAt
) {
}
