package com.interviewiq.dto.analytics;

import com.interviewiq.dto.interview.InterviewHistoryItemResponse;

import java.util.List;

public record DashboardResponse(
        String fullName,
        String targetRoleLabel,
        long totalInterviewsCompleted,
        Double averageScore,
        String readinessIndicator,
        String strongestTopic,
        Double strongestTopicScore,
        String weakestTopic,
        Double weakestTopicScore,
        long pendingRoadmapTasks,
        List<InterviewHistoryItemResponse> recentInterviews
) {
}
