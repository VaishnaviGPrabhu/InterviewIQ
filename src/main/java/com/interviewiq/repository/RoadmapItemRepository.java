package com.interviewiq.repository;

import com.interviewiq.entity.RoadmapItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoadmapItemRepository extends JpaRepository<RoadmapItem, Long> {

    @Query("""
            SELECT r FROM RoadmapItem r
            JOIN FETCH r.topic t
            WHERE r.user.id = :userId
            ORDER BY
                CASE r.priority
                    WHEN com.interviewiq.entity.Priority.HIGH THEN 1
                    WHEN com.interviewiq.entity.Priority.MEDIUM THEN 2
                    ELSE 3
                END,
                r.updatedAt DESC
            """)
    List<RoadmapItem> findAllByUserIdOrdered(@Param("userId") Long userId);

    Optional<RoadmapItem> findByIdAndUserId(Long id, Long userId);

    Optional<RoadmapItem> findByUserIdAndTopicId(Long userId, Long topicId);
}
