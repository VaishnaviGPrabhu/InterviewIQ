package com.interviewiq.repository;

public interface TopicScoreAggregation {
    Long getTopicId();
    String getTopicName();
    String getTopicSlug();
    Double getAverageScore();
    Long getAttemptCount();
    Double getBestScore();
    Double getLowestScore();
}
