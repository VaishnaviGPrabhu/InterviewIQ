package com.interviewiq.dto.interview;

import com.interviewiq.entity.Difficulty;

public record InterviewQuestionItemResponse(
        Long questionId,
        Integer questionOrder,
        String topicName,
        Difficulty difficulty,
        String difficultyLabel,
        String questionText,
        String userAnswer,
        boolean answered
) {
}
