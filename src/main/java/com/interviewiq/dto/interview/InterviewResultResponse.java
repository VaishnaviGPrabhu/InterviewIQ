package com.interviewiq.dto.interview;

import com.interviewiq.entity.Role;
import com.interviewiq.entity.SessionDifficulty;
import com.interviewiq.entity.SessionStatus;

import java.time.LocalDateTime;
import java.util.List;

public record InterviewResultResponse(
        Long sessionId,
        Role role,
        String roleLabel,
        SessionDifficulty difficulty,
        String difficultyLabel,
        String selectedTopics,
        Integer totalQuestions,
        Integer durationMinutes,
        long actualDurationSeconds,
        SessionStatus status,
        Double overallScore,
        String overallFeedback,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        List<QuestionEvaluationDetailResponse> questions
) {
}
