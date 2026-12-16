package com.interviewiq.repository;

import com.interviewiq.entity.InterviewSession;
import com.interviewiq.entity.Role;
import com.interviewiq.entity.SessionDifficulty;
import com.interviewiq.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface InterviewSessionRepository extends JpaRepository<InterviewSession, Long> {

    Optional<InterviewSession> findByIdAndUserId(Long id, Long userId);

    @Query("""
            SELECT DISTINCT s FROM InterviewSession s
            LEFT JOIN FETCH s.answers a
            LEFT JOIN FETCH a.question q
            LEFT JOIN FETCH q.topic
            LEFT JOIN FETCH a.evaluation
            WHERE s.id = :sessionId AND s.user.id = :userId
            """)
    Optional<InterviewSession> findDetailedByIdAndUserId(
            @Param("sessionId") Long sessionId,
            @Param("userId") Long userId);

    @Query("""
            SELECT s FROM InterviewSession s
            WHERE s.user.id = :userId
              AND (:role IS NULL OR s.role = :role)
              AND (:difficulty IS NULL OR s.difficulty = :difficulty)
              AND (:status IS NULL OR s.status = :status)
            ORDER BY s.startedAt DESC
            """)
    List<InterviewSession> findHistoryByUser(
            @Param("userId") Long userId,
            @Param("role") Role role,
            @Param("difficulty") SessionDifficulty difficulty,
            @Param("status") SessionStatus status);

    List<InterviewSession> findTop5ByUserIdOrderByStartedAtDesc(Long userId);

    List<InterviewSession> findByUserIdAndStatusOrderByCompletedAtAsc(Long userId, SessionStatus status);

    long countByUserIdAndStatus(Long userId, SessionStatus status);

    @Query("SELECT AVG(s.overallScore) FROM InterviewSession s WHERE s.user.id = :userId AND s.status = com.interviewiq.entity.SessionStatus.COMPLETED AND s.overallScore IS NOT NULL")
    Double findAverageOverallScoreByUserId(@Param("userId") Long userId);
}
