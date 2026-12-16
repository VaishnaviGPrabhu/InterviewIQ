package com.interviewiq.controller;

import com.interviewiq.dto.roadmap.RoadmapItemResponse;
import com.interviewiq.dto.roadmap.UpdateRoadmapStatusRequest;
import com.interviewiq.security.SecurityUtils;
import com.interviewiq.service.RoadmapService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roadmap")
public class RoadmapController {

    private final RoadmapService roadmapService;

    public RoadmapController(RoadmapService roadmapService) {
        this.roadmapService = roadmapService;
    }

    @GetMapping
    public ResponseEntity<List<RoadmapItemResponse>> getRoadmap() {
        return ResponseEntity.ok(roadmapService.getRoadmap(SecurityUtils.getCurrentUserId()));
    }

    @PostMapping("/sync")
    public ResponseEntity<List<RoadmapItemResponse>> syncRoadmap() {
        return ResponseEntity.ok(roadmapService.syncRoadmapForUser(SecurityUtils.getCurrentUserId()));
    }

    @PatchMapping("/{itemId}/status")
    public ResponseEntity<RoadmapItemResponse> updateStatus(
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateRoadmapStatusRequest request) {
        return ResponseEntity.ok(
                roadmapService.updateStatus(SecurityUtils.getCurrentUserId(), itemId, request.status()));
    }
}
