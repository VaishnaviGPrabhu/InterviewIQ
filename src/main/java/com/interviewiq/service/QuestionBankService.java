package com.interviewiq.service;

import com.interviewiq.dto.question.QuestionResponse;
import com.interviewiq.dto.question.RoleInfoResponse;
import com.interviewiq.dto.question.TopicResponse;
import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Question;
import com.interviewiq.entity.Role;
import com.interviewiq.entity.Topic;
import com.interviewiq.repository.QuestionRepository;
import com.interviewiq.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Service
public class QuestionBankService {

    private final TopicRepository topicRepository;
    private final QuestionRepository questionRepository;

    public QuestionBankService(TopicRepository topicRepository, QuestionRepository questionRepository) {
        this.topicRepository = topicRepository;
        this.questionRepository = questionRepository;
    }

    public List<RoleInfoResponse> getAllRoles() {
        return Arrays.stream(Role.values())
                .map(role -> new RoleInfoResponse(role.name(), role.getDisplayName()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TopicResponse> getAllTopics() {
        List<Topic> topics = topicRepository.findAllByOrderByNameAsc();
        return topics.stream()
                .map(topic -> new TopicResponse(
                        topic.getId(),
                        topic.getName(),
                        topic.getSlug(),
                        topic.getDescription(),
                        questionRepository.countByTopicId(topic.getId())
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestions(Role role, Difficulty difficulty, Long topicId) {
        return questionRepository.findFiltered(role, difficulty, topicId).stream()
                .map(this::toQuestionResponse)
                .toList();
    }

    private QuestionResponse toQuestionResponse(Question q) {
        List<String> concepts = Arrays.stream(q.getExpectedConcepts().split("\\|"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        return new QuestionResponse(
                q.getId(),
                q.getTopic().getId(),
                q.getTopic().getName(),
                q.getRole(),
                q.getRole().getDisplayName(),
                q.getDifficulty(),
                q.getDifficulty().getDisplayName(),
                q.getQuestionText(),
                concepts,
                q.getSuggestedAnswer()
        );
    }
}
