package com.interviewiq.service;

import com.interviewiq.dto.analytics.ScoreTrendPointDto;
import com.interviewiq.dto.analytics.SkillAnalyticsResponse;
import com.interviewiq.dto.analytics.TopicPerformanceDto;
import com.interviewiq.entity.InterviewSession;
import com.interviewiq.entity.SessionStatus;
import com.interviewiq.repository.AnswerEvaluationRepository;
import com.interviewiq.repository.InterviewSessionRepository;
import com.interviewiq.repository.TopicScoreAggregation;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class AnalyticsService {

    private static final int MIN_ATTEMPTS_FOR_CLASSIFICATION = 2;
    private static final double STRONG_THRESHOLD = 7.0;
    private static final double WEAK_THRESHOLD = 6.0;

    private final AnswerEvaluationRepository evaluationRepository;
    private final InterviewSessionRepository sessionRepository;

    public AnalyticsService(
            AnswerEvaluationRepository evaluationRepository,
            InterviewSessionRepository sessionRepository) {
        this.evaluationRepository = evaluationRepository;
        this.sessionRepository = sessionRepository;
    }

    @Transactional(readOnly = true)
    public SkillAnalyticsResponse getSkillAnalytics(Long userId) {
        List<TopicScoreAggregation> aggregations = evaluationRepository.aggregateTopicPerformanceByUserId(userId);

        List<TopicPerformanceDto> allTopics = new ArrayList<>();
        List<TopicPerformanceDto> strongTopics = new ArrayList<>();
        List<TopicPerformanceDto> weakTopics = new ArrayList<>();
        List<TopicPerformanceDto> insufficientTopics = new ArrayList<>();

        long totalAnswers = 0;
        double weightedScoreSum = 0.0;

        for (TopicScoreAggregation agg : aggregations) {
            double avg = round1(agg.getAverageScore() != null ? agg.getAverageScore() : 0.0);
            long count = agg.getAttemptCount() != null ? agg.getAttemptCount() : 0L;
            double best = round1(agg.getBestScore() != null ? agg.getBestScore() : 0.0);
            double lowest = round1(agg.getLowestScore() != null ? agg.getLowestScore() : 0.0);

            totalAnswers += count;
            weightedScoreSum += (agg.getAverageScore() != null ? agg.getAverageScore() : 0.0) * count;

            String classification = classifyTopic(avg, count);
            TopicPerformanceDto dto = new TopicPerformanceDto(
                    agg.getTopicId(),
                    agg.getTopicName(),
                    agg.getTopicSlug(),
                    avg,
                    count,
                    best,
                    lowest,
                    classification
            );

            allTopics.add(dto);
            switch (classification) {
                case "STRONG" -> strongTopics.add(dto);
                case "WEAK" -> weakTopics.add(dto);
                case "INSUFFICIENT_ATTEMPTS" -> insufficientTopics.add(dto);
                default -> {
                    // DEVELOPING (6.0 - 6.9 with >= 2 attempts) stays in allTopics
                }
            }
        }

        strongTopics.sort(Comparator.comparing(TopicPerformanceDto::averageScore).reversed());
        weakTopics.sort(Comparator.comparing(TopicPerformanceDto::averageScore));

        Double overallAverage = totalAnswers > 0 ? round1(weightedScoreSum / totalAnswers) : null;

        List<InterviewSession> completedSessions = sessionRepository
                .findByUserIdAndStatusOrderByCompletedAtAsc(userId, SessionStatus.COMPLETED);
        List<ScoreTrendPointDto> trends = completedSessions.stream()
                .filter(s -> s.getOverallScore() != null && s.getCompletedAt() != null)
                .map(s -> new ScoreTrendPointDto(
                        s.getId(),
                        s.getCompletedAt(),
                        round1(s.getOverallScore()),
                        s.getRole().getDisplayName()
                ))
                .toList();

        return new SkillAnalyticsResponse(
                totalAnswers,
                overallAverage,
                allTopics,
                strongTopics,
                weakTopics,
                insufficientTopics,
                trends
        );
    }

    private String classifyTopic(double averageScore, long attemptCount) {
        if (attemptCount < MIN_ATTEMPTS_FOR_CLASSIFICATION) {
            return "INSUFFICIENT_ATTEMPTS";
        }
        if (averageScore >= STRONG_THRESHOLD) {
            return "STRONG";
        }
        if (averageScore < WEAK_THRESHOLD) {
            return "WEAK";
        }
        return "DEVELOPING";
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
