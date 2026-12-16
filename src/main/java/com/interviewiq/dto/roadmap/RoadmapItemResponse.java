package com.interviewiq.dto.roadmap;

import com.interviewiq.entity.Priority;
import com.interviewiq.entity.RoadmapStatus;

import java.time.LocalDateTime;

public record RoadmapItemResponse(
        Long id,
        Long topicId,
        String topicName,
        Priority priority,
        Double averageScore,
        String reason,
        String recommendedAction,
        String practiceObjective,
        RoadmapStatus status,
        LocalDateTime updatedAt
) {
}
