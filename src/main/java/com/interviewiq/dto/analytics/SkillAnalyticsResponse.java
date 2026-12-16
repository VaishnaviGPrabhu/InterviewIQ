package com.interviewiq.dto.analytics;

import java.util.List;

public record SkillAnalyticsResponse(
        long totalEvaluatedAnswers,
        Double overallAverageScore,
        List<TopicPerformanceDto> allTopics,
        List<TopicPerformanceDto> strongTopics,
        List<TopicPerformanceDto> weakTopics,
        List<TopicPerformanceDto> insufficientAttemptTopics,
        List<ScoreTrendPointDto> scoreTrends
) {
}
