package com.interviewiq.dto.question;

public record TopicResponse(
        Long id,
        String name,
        String slug,
        String description,
        long questionCount
) {
}
