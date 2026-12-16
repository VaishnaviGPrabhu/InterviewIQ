package com.interviewiq.dto.interview;

import java.time.LocalDateTime;

public record SaveAnswerResponse(
        Long sessionId,
        Long questionId,
        boolean answered,
        LocalDateTime savedAt
) {
}
