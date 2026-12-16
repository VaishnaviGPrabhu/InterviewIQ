package com.interviewiq.controller;

import com.interviewiq.dto.analytics.SkillAnalyticsResponse;
import com.interviewiq.security.SecurityUtils;
import com.interviewiq.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/skills")
    public ResponseEntity<SkillAnalyticsResponse> getSkillAnalytics() {
        return ResponseEntity.ok(analyticsService.getSkillAnalytics(SecurityUtils.getCurrentUserId()));
    }
}
