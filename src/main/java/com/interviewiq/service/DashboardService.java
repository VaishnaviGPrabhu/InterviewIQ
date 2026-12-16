package com.interviewiq.service;

import com.interviewiq.dto.analytics.DashboardResponse;
import com.interviewiq.dto.interview.InterviewHistoryItemResponse;
import com.interviewiq.entity.RoadmapStatus;
import com.interviewiq.entity.SessionStatus;
import com.interviewiq.entity.User;
import com.interviewiq.exception.ResourceNotFoundException;
import com.interviewiq.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    private final UserRepository userRepository;
    private final InterviewSessionRepository sessionRepository;
    private final AnswerEvaluationRepository evaluationRepository;
    private final RoadmapItemRepository roadmapItemRepository;

    public DashboardService(
            UserRepository userRepository,
            InterviewSessionRepository sessionRepository,
            AnswerEvaluationRepository evaluationRepository,
            RoadmapItemRepository roadmapItemRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.evaluationRepository = evaluationRepository;
        this.roadmapItemRepository = roadmapItemRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));

        long completedCount = sessionRepository.countByUserIdAndStatus(userId, SessionStatus.COMPLETED);
        Double rawAvg = sessionRepository.findAverageOverallScoreByUserId(userId);
        Double averageScore = rawAvg != null ? round1(rawAvg) : null;

        List<TopicScoreAggregation> topicStats = evaluationRepository.aggregateTopicPerformanceByUserId(userId);
        TopicScoreAggregation strongest = topicStats.stream()
                .max(Comparator.comparingDouble(t -> t.getAverageScore() != null ? t.getAverageScore() : 0.0))
                .orElse(null);
        TopicScoreAggregation weakest = topicStats.stream()
                .min(Comparator.comparingDouble(t -> t.getAverageScore() != null ? t.getAverageScore() : 0.0))
                .orElse(null);

        long pendingRoadmapTasks = roadmapItemRepository.findAllByUserIdOrdered(userId).stream()
                .filter(item -> item.getStatus() != RoadmapStatus.COMPLETED)
                .count();

        List<InterviewHistoryItemResponse> recentInterviews = sessionRepository
                .findTop5ByUserIdOrderByStartedAtDesc(userId)
                .stream()
                .map(InterviewService::toHistoryItem)
                .toList();

        return new DashboardResponse(
                user.getFullName(),
                user.getTargetRole().getDisplayName(),
                completedCount,
                averageScore,
                computeReadinessIndicator(completedCount, averageScore),
                strongest != null ? strongest.getTopicName() : null,
                strongest != null && strongest.getAverageScore() != null ? round1(strongest.getAverageScore()) : null,
                weakest != null ? weakest.getTopicName() : null,
                weakest != null && weakest.getAverageScore() != null ? round1(weakest.getAverageScore()) : null,
                pendingRoadmapTasks,
                recentInterviews
        );
    }

    private String computeReadinessIndicator(long completedCount, Double averageScore) {
        if (completedCount == 0 || averageScore == null) {
            return "Getting Started";
        }
        if (averageScore >= 8.0) {
            return "Interview Ready";
        }
        if (averageScore >= 6.5) {
            return "On Track";
        }
        if (averageScore >= 4.5) {
            return "Building Momentum";
        }
        return "Needs Focused Practice";
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
