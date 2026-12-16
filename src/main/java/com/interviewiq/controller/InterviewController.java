package com.interviewiq.controller;

import com.interviewiq.dto.interview.*;
import com.interviewiq.entity.Role;
import com.interviewiq.entity.SessionDifficulty;
import com.interviewiq.entity.SessionStatus;
import com.interviewiq.security.SecurityUtils;
import com.interviewiq.service.InterviewService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/interviews")
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    @PostMapping("/start")
    public ResponseEntity<InterviewSessionResponse> startInterview(@Valid @RequestBody StartInterviewRequest request) {
        InterviewSessionResponse session = interviewService.startInterview(SecurityUtils.getCurrentUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<InterviewSessionResponse> getSession(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getSession(SecurityUtils.getCurrentUserId(), sessionId));
    }

    @PutMapping("/{sessionId}/answers/{questionId}")
    public ResponseEntity<SaveAnswerResponse> saveAnswer(
            @PathVariable Long sessionId,
            @PathVariable Long questionId,
            @Valid @RequestBody SaveAnswerRequest request) {
        return ResponseEntity.ok(
                interviewService.saveAnswer(SecurityUtils.getCurrentUserId(), sessionId, questionId, request));
    }

    @PostMapping("/{sessionId}/submit")
    public ResponseEntity<InterviewResultResponse> submitInterview(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.submitInterview(SecurityUtils.getCurrentUserId(), sessionId));
    }

    @GetMapping("/{sessionId}/results")
    public ResponseEntity<InterviewResultResponse> getResults(@PathVariable Long sessionId) {
        return ResponseEntity.ok(interviewService.getResults(SecurityUtils.getCurrentUserId(), sessionId));
    }

    @GetMapping("/history")
    public ResponseEntity<List<InterviewHistoryItemResponse>> getHistory(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) SessionDifficulty difficulty,
            @RequestParam(required = false) SessionStatus status) {
        return ResponseEntity.ok(
                interviewService.getHistory(SecurityUtils.getCurrentUserId(), role, difficulty, status));
    }
}
