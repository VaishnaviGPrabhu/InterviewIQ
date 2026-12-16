package com.interviewiq.service;

import com.interviewiq.dto.roadmap.RoadmapItemResponse;
import com.interviewiq.entity.*;
import com.interviewiq.exception.ResourceNotFoundException;
import com.interviewiq.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class RoadmapService {

    private static final double WEAK_TOPIC_CUTOFF = 6.5;

    private static final Map<String, String> TOPIC_RECOMMENDATIONS = Map.ofEntries(
            Map.entry("java-fundamentals", "Review JVM memory areas (Stack vs Heap), String immutability, equals/hashCode contract, and concurrency primitives."),
            Map.entry("oop", "Practice designing class hierarchies using SOLID principles, interfaces vs abstract classes, and composition over inheritance."),
            Map.entry("collections", "Trace HashMap internals (buckets, collisions, treeification), ArrayList vs LinkedList complexity, and Comparable/Comparator."),
            Map.entry("exception-handling", "Practice checked vs unchecked exceptions, try-with-resources with AutoCloseable, and centralized @RestControllerAdvice handling."),
            Map.entry("sql", "Write JOIN, GROUP BY/HAVING, subquery, and window function (ROW_NUMBER, DENSE_RANK) queries and inspect plans with EXPLAIN ANALYZE."),
            Map.entry("dbms", "Revise 1NF-3NF normalization, ACID guarantees, B-Tree index trade-offs, and isolation levels."),
            Map.entry("dsa", "Solve core array, hash map, stack/queue, tree/graph (BFS/DFS), and heap problems while articulating Big-O complexity."),
            Map.entry("html", "Focus on semantic HTML5 landmarks, accessible form labeling, script async/defer behavior, and Critical Rendering Path basics."),
            Map.entry("css", "Practice box-sizing: border-box, Flexbox vs Grid layouts, specificity calculation, and responsive mobile-first design."),
            Map.entry("javascript", "Strengthen understanding of closures, var/let/const scoping, Promises/async-await error handling, and the Event Loop."),
            Map.entry("rest-apis", "Review HTTP method idempotency, REST status codes, statelessness, DTO design, and consistent error/pagination envelopes."),
            Map.entry("spring-boot", "Revise IoC/constructor injection, @Service/@Repository stereotypes, Spring Data JPA N+1 fixes, and Spring Security filter chains."),
            Map.entry("software-engineering", "Practice explaining Git merge vs rebase, JUnit 5 + Mockito testing, design patterns, and CI/CD fundamentals."),
            Map.entry("python-data-analysis", "Practice NumPy vectorization, Pandas loc/iloc filtering, leakage-free preprocessing pipelines, and class imbalance strategies."),
            Map.entry("statistics-probability", "Review Central Limit Theorem, p-values and Type I/II errors, Bias-Variance tradeoff, and Bayes Theorem."),
            Map.entry("machine-learning-ai", "Study Precision/Recall/F1, L1 vs L2 regularization, bagging vs boosting, and Transformer self-attention / RAG concepts.")
    );

    private final RoadmapItemRepository roadmapItemRepository;
    private final AnswerEvaluationRepository evaluationRepository;
    private final TopicRepository topicRepository;
    private final UserRepository userRepository;

    public RoadmapService(
            RoadmapItemRepository roadmapItemRepository,
            AnswerEvaluationRepository evaluationRepository,
            TopicRepository topicRepository,
            UserRepository userRepository) {
        this.roadmapItemRepository = roadmapItemRepository;
        this.evaluationRepository = evaluationRepository;
        this.topicRepository = topicRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<RoadmapItemResponse> getRoadmap(Long userId) {
        return roadmapItemRepository.findAllByUserIdOrdered(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<RoadmapItemResponse> syncRoadmapForUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));

        List<TopicScoreAggregation> aggregations = evaluationRepository.aggregateTopicPerformanceByUserId(userId);

        for (TopicScoreAggregation agg : aggregations) {
            double avg = round1(agg.getAverageScore() != null ? agg.getAverageScore() : 0.0);
            long attempts = agg.getAttemptCount() != null ? agg.getAttemptCount() : 0L;

            if (avg < WEAK_TOPIC_CUTOFF) {
                Topic topic = topicRepository.findById(agg.getTopicId())
                        .orElseThrow(() -> new ResourceNotFoundException("Topic not found."));

                Priority priority = determinePriority(avg);
                String reason = String.format(
                        "Average score is %.1f/10 across %d evaluated answer(s), below the %.1f readiness target.",
                        avg, attempts, WEAK_TOPIC_CUTOFF);

                String recommendedAction = TOPIC_RECOMMENDATIONS.getOrDefault(
                        topic.getSlug(),
                        "Review core concepts and model answers for " + topic.getName() + " to cover missing fundamentals.");

                String practiceObjective = String.format(
                        "Complete a focused 5-question %s practice session and reach an average score of 7.5+/10.",
                        topic.getName());

                RoadmapItem item = roadmapItemRepository.findByUserIdAndTopicId(userId, topic.getId())
                        .orElseGet(() -> {
                            RoadmapItem created = new RoadmapItem();
                            created.setUser(user);
                            created.setTopic(topic);
                            created.setStatus(RoadmapStatus.TO_DO);
                            return created;
                        });

                item.setPriority(priority);
                item.setAverageScore(avg);
                item.setReason(reason);
                item.setRecommendedAction(recommendedAction);
                item.setPracticeObjective(practiceObjective);
                roadmapItemRepository.save(item);
            } else {
                roadmapItemRepository.findByUserIdAndTopicId(userId, agg.getTopicId())
                        .ifPresent(existing -> {
                            existing.setAverageScore(avg);
                            existing.setPriority(Priority.LOW);
                            existing.setStatus(RoadmapStatus.COMPLETED);
                            existing.setReason(String.format(
                                    "Target reached! Average score improved to %.1f/10 across %d evaluated answer(s).",
                                    avg, attempts));
                            roadmapItemRepository.save(existing);
                        });
            }
        }

        return getRoadmap(userId);
    }

    @Transactional
    public RoadmapItemResponse updateStatus(Long userId, Long itemId, RoadmapStatus status) {
        RoadmapItem item = roadmapItemRepository.findByIdAndUserId(itemId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap item not found."));
        item.setStatus(status);
        RoadmapItem saved = roadmapItemRepository.save(item);
        return toResponse(saved);
    }

    private Priority determinePriority(double averageScore) {
        if (averageScore < 4.5) {
            return Priority.HIGH;
        }
        if (averageScore < 6.0) {
            return Priority.MEDIUM;
        }
        return Priority.LOW;
    }

    private RoadmapItemResponse toResponse(RoadmapItem item) {
        return new RoadmapItemResponse(
                item.getId(),
                item.getTopic().getId(),
                item.getTopic().getName(),
                item.getPriority(),
                item.getAverageScore(),
                item.getReason(),
                item.getRecommendedAction(),
                item.getPracticeObjective(),
                item.getStatus(),
                item.getUpdatedAt()
        );
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
