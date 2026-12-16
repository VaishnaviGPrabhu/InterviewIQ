package com.interviewiq.evaluation;

import java.util.List;

public record EvaluationResult(
        double score,
        double conceptCoverageScore,
        double keywordRelevanceScore,
        double completenessScore,
        double qualityScore,
        List<String> strengths,
        List<String> missingConcepts,
        String feedbackSummary,
        String suggestedAnswer,
        String evaluatorType
) {
}
