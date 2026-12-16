package com.interviewiq.repository;

import com.interviewiq.entity.AnswerEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnswerEvaluationRepository extends JpaRepository<AnswerEvaluation, Long> {

    @Query("""
            SELECT t.id AS topicId,
                   t.name AS topicName,
                   t.slug AS topicSlug,
                   AVG(e.score) AS averageScore,
                   COUNT(e.id) AS attemptCount,
                   MAX(e.score) AS bestScore,
                   MIN(e.score) AS lowestScore
            FROM AnswerEvaluation e
            JOIN e.answer a
            JOIN a.session s
            JOIN a.question q
            JOIN q.topic t
            WHERE s.user.id = :userId
              AND s.status = com.interviewiq.entity.SessionStatus.COMPLETED
            GROUP BY t.id, t.name, t.slug
            ORDER BY AVG(e.score) ASC, COUNT(e.id) DESC
            """)
    List<TopicScoreAggregation> aggregateTopicPerformanceByUserId(@Param("userId") Long userId);

    @Query("""
            SELECT e FROM AnswerEvaluation e
            JOIN FETCH e.answer a
            JOIN FETCH a.session s
            JOIN FETCH a.question q
            JOIN FETCH q.topic t
            WHERE s.user.id = :userId
              AND s.status = com.interviewiq.entity.SessionStatus.COMPLETED
            ORDER BY s.completedAt ASC, a.questionOrder ASC
            """)
    List<AnswerEvaluation> findCompletedEvaluationsByUserId(@Param("userId") Long userId);
}
