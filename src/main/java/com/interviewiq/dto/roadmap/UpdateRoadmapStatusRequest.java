package com.interviewiq.dto.roadmap;

import com.interviewiq.entity.RoadmapStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateRoadmapStatusRequest(
        @NotNull(message = "Status is required")
        RoadmapStatus status
) {
}
