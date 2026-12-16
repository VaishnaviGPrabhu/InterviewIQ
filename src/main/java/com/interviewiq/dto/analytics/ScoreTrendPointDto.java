package com.interviewiq.dto.analytics;

import java.time.LocalDateTime;

public record ScoreTrendPointDto(
        Long sessionId,
        LocalDateTime completedAt,
        Double score,
        String roleLabel
) {
}
