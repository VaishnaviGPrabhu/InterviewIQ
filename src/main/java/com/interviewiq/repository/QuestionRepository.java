package com.interviewiq.repository;

import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Question;
import com.interviewiq.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("""
            SELECT q FROM Question q
            JOIN FETCH q.topic t
            WHERE (:role IS NULL OR q.role = :role)
              AND (:difficulty IS NULL OR q.difficulty = :difficulty)
              AND (:topicId IS NULL OR t.id = :topicId)
            ORDER BY t.name ASC, q.difficulty ASC, q.id ASC
            """)
    List<Question> findFiltered(
            @Param("role") Role role,
            @Param("difficulty") Difficulty difficulty,
            @Param("topicId") Long topicId);

    @Query("""
            SELECT q FROM Question q
            JOIN FETCH q.topic t
            WHERE q.role = :role
              AND t.id IN :topicIds
              AND (:difficulty IS NULL OR q.difficulty = :difficulty)
            """)
    List<Question> findByRoleAndTopicIdsAndDifficulty(
            @Param("role") Role role,
            @Param("topicIds") Collection<Long> topicIds,
            @Param("difficulty") Difficulty difficulty);

    @Query("""
            SELECT q FROM Question q
            JOIN FETCH q.topic t
            WHERE t.id IN :topicIds
              AND (:difficulty IS NULL OR q.difficulty = :difficulty)
            """)
    List<Question> findByTopicIdsAndDifficulty(
            @Param("topicIds") Collection<Long> topicIds,
            @Param("difficulty") Difficulty difficulty);

    @Query("""
            SELECT q FROM Question q
            JOIN FETCH q.topic t
            WHERE t.id IN :topicIds
            """)
    List<Question> findByTopicIds(@Param("topicIds") Collection<Long> topicIds);

    long countByTopicId(Long topicId);
}
