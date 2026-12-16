package com.interviewiq.dto.interview;

import com.interviewiq.entity.Role;
import com.interviewiq.entity.SessionDifficulty;
import com.interviewiq.entity.SessionStatus;

import java.time.LocalDateTime;
import java.util.List;

public record InterviewSessionResponse(
        Long id,
        Role role,
        String roleLabel,
        SessionDifficulty difficulty,
        String difficultyLabel,
        String selectedTopics,
        Integer totalQuestions,
        Integer durationMinutes,
        SessionStatus status,
        LocalDateTime startedAt,
        LocalDateTime expiresAt,
        long remainingSeconds,
        List<InterviewQuestionItemResponse> questions
) {
}
