package com.interviewiq.dto.interview;

import com.interviewiq.entity.Difficulty;

import java.util.List;

public record QuestionEvaluationDetailResponse(
        Long questionId,
        Integer questionOrder,
        String topicName,
        Difficulty difficulty,
        String difficultyLabel,
        String questionText,
        String userAnswer,
        Double score,
        Double conceptCoverageScore,
        Double keywordRelevanceScore,
        Double completenessScore,
        Double qualityScore,
        List<String> strengths,
        List<String> missingConcepts,
        String feedbackSummary,
        String suggestedAnswer,
        String evaluatorType
) {
}
