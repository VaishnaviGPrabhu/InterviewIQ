package com.interviewiq.dto.question;

import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Role;

import java.util.List;

public record QuestionResponse(
        Long id,
        Long topicId,
        String topicName,
        Role role,
        String roleLabel,
        Difficulty difficulty,
        String difficultyLabel,
        String questionText,
        List<String> expectedConcepts,
        String suggestedAnswer
) {
}
