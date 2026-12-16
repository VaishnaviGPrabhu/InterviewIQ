package com.interviewiq.dto.interview;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SaveAnswerRequest(
        @NotNull(message = "Answer text must not be null")
        @Size(max = 10000, message = "Answer cannot exceed 10,000 characters")
        String answerText
) {
}
