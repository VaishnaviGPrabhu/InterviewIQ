package com.interviewiq.service;

import com.interviewiq.dto.analytics.SkillAnalyticsResponse;
import com.interviewiq.dto.roadmap.RoadmapItemResponse;
import com.interviewiq.entity.*;
import com.interviewiq.repository.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsAndRoadmapServiceTest {

    @Mock private AnswerEvaluationRepository evaluationRepository;
    @Mock private InterviewSessionRepository sessionRepository;
    @Mock private RoadmapItemRepository roadmapItemRepository;
    @Mock private TopicRepository topicRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @InjectMocks
    private RoadmapService roadmapService;

    @Test
    void skillAnalyticsClassifiesStrongWeakAndInsufficientTopics() {
        TopicScoreAggregation strong = mockAgg(1L, "Java Fundamentals", "java-fundamentals", 8.2, 4L, 9.5, 7.0);
        TopicScoreAggregation weak = mockAgg(2L, "SQL", "sql", 4.3, 3L, 5.5, 3.0);
        TopicScoreAggregation insufficient = mockAgg(3L, "DBMS", "dbms", 9.0, 1L, 9.0, 9.0);

        InterviewSession session = new InterviewSession();
        session.setId(10L);
        session.setRole(Role.JAVA_DEVELOPER);
        session.setOverallScore(6.5);
        session.setCompletedAt(LocalDateTime.now());

        when(evaluationRepository.aggregateTopicPerformanceByUserId(1L))
                .thenReturn(List.of(weak, strong, insufficient));
        when(sessionRepository.findByUserIdAndStatusOrderByCompletedAtAsc(1L, SessionStatus.COMPLETED))
                .thenReturn(List.of(session));

        SkillAnalyticsResponse response = analyticsService.getSkillAnalytics(1L);

        assertThat(response.totalEvaluatedAnswers()).isEqualTo(8L);
        assertThat(response.strongTopics()).extracting("topicName").containsExactly("Java Fundamentals");
        assertThat(response.weakTopics()).extracting("topicName").containsExactly("SQL");
        assertThat(response.insufficientAttemptTopics()).extracting("topicName").containsExactly("DBMS");
        assertThat(response.scoreTrends()).hasSize(1);
    }

    @Test
    void syncRoadmapGeneratesHighPriorityItemForWeakTopicAndPreservesExistingStatus() {
        User user = new User();
        user.setId(1L);

        Topic sqlTopic = new Topic();
        sqlTopic.setId(2L);
        sqlTopic.setName("SQL");
        sqlTopic.setSlug("sql");

        TopicScoreAggregation weakSql = mockAgg(2L, "SQL", "sql", 3.8, 2L, 4.5, 3.1);

        RoadmapItem existing = new RoadmapItem();
        existing.setId(99L);
        existing.setUser(user);
        existing.setTopic(sqlTopic);
        existing.setStatus(RoadmapStatus.IN_PROGRESS);
        existing.setUpdatedAt(LocalDateTime.now());

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(evaluationRepository.aggregateTopicPerformanceByUserId(1L)).thenReturn(List.of(weakSql));
        when(topicRepository.findById(2L)).thenReturn(Optional.of(sqlTopic));
        when(roadmapItemRepository.findByUserIdAndTopicId(1L, 2L)).thenReturn(Optional.of(existing));
        when(roadmapItemRepository.save(any(RoadmapItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(roadmapItemRepository.findAllByUserIdOrdered(1L)).thenReturn(List.of(existing));

        List<RoadmapItemResponse> items = roadmapService.syncRoadmapForUser(1L);

        ArgumentCaptor<RoadmapItem> captor = ArgumentCaptor.forClass(RoadmapItem.class);
        verify(roadmapItemRepository).save(captor.capture());

        RoadmapItem saved = captor.getValue();
        assertThat(saved.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(saved.getStatus()).isEqualTo(RoadmapStatus.IN_PROGRESS);
        assertThat(items).hasSize(1);
        assertThat(items.get(0).topicName()).isEqualTo("SQL");
    }

    @Test
    void syncRoadmapMarksExistingItemCompletedWhenTopicScoreImprovesAboveTarget() {
        User user = new User();
        user.setId(1L);

        Topic sqlTopic = new Topic();
        sqlTopic.setId(2L);
        sqlTopic.setName("SQL");
        sqlTopic.setSlug("sql");

        TopicScoreAggregation improvedSql = mockAgg(2L, "SQL", "sql", 7.8, 4L, 9.0, 6.5);

        RoadmapItem existing = new RoadmapItem();
        existing.setId(99L);
        existing.setUser(user);
        existing.setTopic(sqlTopic);
        existing.setPriority(Priority.HIGH);
        existing.setStatus(RoadmapStatus.IN_PROGRESS);
        existing.setUpdatedAt(LocalDateTime.now());

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(evaluationRepository.aggregateTopicPerformanceByUserId(1L)).thenReturn(List.of(improvedSql));
        when(roadmapItemRepository.findByUserIdAndTopicId(1L, 2L)).thenReturn(Optional.of(existing));
        when(roadmapItemRepository.save(any(RoadmapItem.class))).thenAnswer(inv -> inv.getArgument(0));
        when(roadmapItemRepository.findAllByUserIdOrdered(1L)).thenReturn(List.of(existing));

        List<RoadmapItemResponse> items = roadmapService.syncRoadmapForUser(1L);

        assertThat(existing.getStatus()).isEqualTo(RoadmapStatus.COMPLETED);
        assertThat(existing.getAverageScore()).isEqualTo(7.8);
        assertThat(existing.getReason()).contains("Target reached!");
        assertThat(items).hasSize(1);
    }

    private TopicScoreAggregation mockAgg(
            Long id, String name, String slug, double avg, long count, double best, double lowest) {
        return new TopicScoreAggregation() {
            @Override public Long getTopicId() { return id; }
            @Override public String getTopicName() { return name; }
            @Override public String getTopicSlug() { return slug; }
            @Override public Double getAverageScore() { return avg; }
            @Override public Long getAttemptCount() { return count; }
            @Override public Double getBestScore() { return best; }
            @Override public Double getLowestScore() { return lowest; }
        };
    }
}
