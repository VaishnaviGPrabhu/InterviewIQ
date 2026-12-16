package com.interviewiq.repository;

import com.interviewiq.entity.InterviewAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InterviewAnswerRepository extends JpaRepository<InterviewAnswer, Long> {
    Optional<InterviewAnswer> findBySessionIdAndQuestionId(Long sessionId, Long questionId);
}
