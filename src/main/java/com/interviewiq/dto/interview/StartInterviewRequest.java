package com.interviewiq.dto.interview;

import com.interviewiq.entity.Role;
import com.interviewiq.entity.SessionDifficulty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record StartInterviewRequest(
        @NotNull(message = "Target role is required")
        Role role,

        @NotNull(message = "Difficulty is required")
        SessionDifficulty difficulty,

        @NotEmpty(message = "Select at least one topic")
        List<Long> topicIds,

        @NotNull(message = "Question count is required")
        @Min(value = 3, message = "Minimum 3 questions per session")
        @Max(value = 15, message = "Maximum 15 questions per session")
        Integer questionCount,

        @Min(value = 5, message = "Minimum duration is 5 minutes")
        @Max(value = 90, message = "Maximum duration is 90 minutes")
        Integer durationMinutes
) {
}
