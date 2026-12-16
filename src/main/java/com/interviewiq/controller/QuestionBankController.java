package com.interviewiq.controller;

import com.interviewiq.dto.question.QuestionResponse;
import com.interviewiq.dto.question.RoleInfoResponse;
import com.interviewiq.dto.question.TopicResponse;
import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Role;
import com.interviewiq.service.QuestionBankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/question-bank")
public class QuestionBankController {

    private final QuestionBankService questionBankService;

    public QuestionBankController(QuestionBankService questionBankService) {
        this.questionBankService = questionBankService;
    }

    @GetMapping("/roles")
    public ResponseEntity<List<RoleInfoResponse>> getRoles() {
        return ResponseEntity.ok(questionBankService.getAllRoles());
    }

    @GetMapping("/topics")
    public ResponseEntity<List<TopicResponse>> getTopics() {
        return ResponseEntity.ok(questionBankService.getAllTopics());
    }

    @GetMapping("/questions")
    public ResponseEntity<List<QuestionResponse>> getQuestions(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) Long topicId) {
        return ResponseEntity.ok(questionBankService.getQuestions(role, difficulty, topicId));
    }
}
