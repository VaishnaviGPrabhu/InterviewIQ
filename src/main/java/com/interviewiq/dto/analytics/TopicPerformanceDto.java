package com.interviewiq.dto.analytics;

public record TopicPerformanceDto(
        Long topicId,
        String topicName,
        String topicSlug,
        Double averageScore,
        long attemptCount,
        Double bestScore,
        Double lowestScore,
        String classification
) {
}
