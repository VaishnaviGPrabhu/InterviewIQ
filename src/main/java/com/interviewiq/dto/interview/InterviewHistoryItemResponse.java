package com.interviewiq.dto.interview;

import com.interviewiq.entity.Role;
import com.interviewiq.entity.SessionDifficulty;
import com.interviewiq.entity.SessionStatus;

import java.time.LocalDateTime;

public record InterviewHistoryItemResponse(
        Long sessionId,
        Role role,
        String roleLabel,
        SessionDifficulty difficulty,
        String difficultyLabel,
        String selectedTopics,
        Integer totalQuestions,
        Integer durationMinutes,
        SessionStatus status,
        Double overallScore,
        LocalDateTime startedAt,
        LocalDateTime completedAt
) {
}
