package com.interviewiq.service;

import com.interviewiq.dto.question.QuestionResponse;
import com.interviewiq.dto.question.TopicResponse;
import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Question;
import com.interviewiq.entity.Role;
import com.interviewiq.entity.Topic;
import com.interviewiq.repository.QuestionRepository;
import com.interviewiq.repository.TopicRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionBankServiceTest {

    @Mock
    private TopicRepository topicRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private QuestionBankService questionBankService;

    @Test
    void getAllTopicsIncludesQuestionCounts() {
        Topic sql = new Topic();
        sql.setId(5L);
        sql.setName("SQL");
        sql.setSlug("sql");
        sql.setDescription("Queries and joins");

        when(topicRepository.findAllByOrderByNameAsc()).thenReturn(List.of(sql));
        when(questionRepository.countByTopicId(5L)).thenReturn(5L);

        List<TopicResponse> topics = questionBankService.getAllTopics();

        assertThat(topics).hasSize(1);
        assertThat(topics.get(0).name()).isEqualTo("SQL");
        assertThat(topics.get(0).questionCount()).isEqualTo(5L);
    }

    @Test
    void getQuestionsParsesExpectedConceptsIntoList() {
        Topic javaTopic = new Topic();
        javaTopic.setId(1L);
        javaTopic.setName("Java Fundamentals");

        Question q = new Question();
        q.setId(11L);
        q.setTopic(javaTopic);
        q.setRole(Role.JAVA_DEVELOPER);
        q.setDifficulty(Difficulty.BEGINNER);
        q.setQuestionText("Explain JVM vs JRE vs JDK.");
        q.setExpectedConcepts("JVM executes bytecode|JRE runtime|JDK compiler");
        q.setSuggestedAnswer("JVM runs bytecode...");

        when(questionRepository.findFiltered(Role.JAVA_DEVELOPER, Difficulty.BEGINNER, 1L))
                .thenReturn(List.of(q));

        List<QuestionResponse> results = questionBankService.getQuestions(Role.JAVA_DEVELOPER, Difficulty.BEGINNER, 1L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).expectedConcepts()).containsExactly("JVM executes bytecode", "JRE runtime", "JDK compiler");
    }
}
