package com.interviewiq.service;

import com.interviewiq.dto.interview.*;
import com.interviewiq.entity.*;
import com.interviewiq.evaluation.AnswerEvaluator;
import com.interviewiq.evaluation.EvaluationResult;
import com.interviewiq.exception.BadRequestException;
import com.interviewiq.exception.ResourceNotFoundException;
import com.interviewiq.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InterviewServiceTest {

    @Mock private InterviewSessionRepository sessionRepository;
    @Mock private InterviewAnswerRepository answerRepository;
    @Mock private QuestionRepository questionRepository;
    @Mock private TopicRepository topicRepository;
    @Mock private UserRepository userRepository;
    @Mock private AnswerEvaluator answerEvaluator;
    @Mock private RoadmapService roadmapService;

    @InjectMocks
    private InterviewService interviewService;

    private User user;
    private Topic topic;
    private Question q1;
    private Question q2;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFullName("Test User");

        topic = new Topic();
        topic.setId(10L);
        topic.setName("Java Fundamentals");
        topic.setSlug("java-fundamentals");

        q1 = buildQuestion(101L, "Question 1");
        q2 = buildQuestion(102L, "Question 2");
    }

    @Test
    void startInterviewCreatesSessionAndPreOrdersQuestions() {
        StartInterviewRequest req = new StartInterviewRequest(
                Role.JAVA_DEVELOPER,
                SessionDifficulty.BEGINNER,
                List.of(10L),
                3,
                15
        );

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(topicRepository.findAllById(List.of(10L))).thenReturn(List.of(topic));
        when(questionRepository.findByRoleAndTopicIdsAndDifficulty(Role.JAVA_DEVELOPER, List.of(10L), Difficulty.BEGINNER))
                .thenReturn(List.of(q1, q2));
        when(questionRepository.findByTopicIdsAndDifficulty(List.of(10L), Difficulty.BEGINNER))
                .thenReturn(List.of(q1, q2));
        when(questionRepository.findByTopicIds(List.of(10L)))
                .thenReturn(List.of(q1, q2));
        when(sessionRepository.save(any(InterviewSession.class))).thenAnswer(inv -> {
            InterviewSession s = inv.getArgument(0);
            s.setId(55L);
            return s;
        });

        InterviewSessionResponse response = interviewService.startInterview(1L, req);

        assertThat(response.id()).isEqualTo(55L);
        assertThat(response.status()).isEqualTo(SessionStatus.IN_PROGRESS);
        assertThat(response.questions()).hasSize(2);
        assertThat(response.durationMinutes()).isEqualTo(15);
    }

    @Test
    void saveAnswerUpdatesTextForInProgressSession() {
        InterviewSession session = buildSession(55L, SessionStatus.IN_PROGRESS);
        InterviewAnswer answer = session.getAnswers().get(0);

        when(sessionRepository.findByIdAndUserId(55L, 1L)).thenReturn(Optional.of(session));
        when(answerRepository.findBySessionIdAndQuestionId(55L, 101L)).thenReturn(Optional.of(answer));

        SaveAnswerResponse res = interviewService.saveAnswer(1L, 55L, 101L, new SaveAnswerRequest("JVM executes bytecode"));

        assertThat(res.answered()).isTrue();
        assertThat(answer.getUserAnswer()).isEqualTo("JVM executes bytecode");
        verify(answerRepository).save(answer);
    }

    @Test
    void submitInterviewEvaluatesAnswersCalculatesAverageAndSyncsRoadmap() {
        InterviewSession session = buildSession(55L, SessionStatus.IN_PROGRESS);
        session.getAnswers().get(0).setUserAnswer("Answer one");
        session.getAnswers().get(1).setUserAnswer("Answer two");

        when(sessionRepository.findDetailedByIdAndUserId(55L, 1L)).thenReturn(Optional.of(session));
        when(answerEvaluator.evaluate(eq(q1), eq("Answer one"))).thenReturn(
                new EvaluationResult(8.0, 4.0, 1.5, 1.3, 1.2, List.of("Strong"), List.of(), "Good", "Model 1", "RULE_BASED"));
        when(answerEvaluator.evaluate(eq(q2), eq("Answer two"))).thenReturn(
                new EvaluationResult(6.0, 3.0, 1.0, 1.0, 1.0, List.of("Okay"), List.of("Missing"), "Fair", "Model 2", "RULE_BASED"));
        when(sessionRepository.save(any(InterviewSession.class))).thenAnswer(inv -> inv.getArgument(0));

        InterviewResultResponse result = interviewService.submitInterview(1L, 55L);

        assertThat(result.status()).isEqualTo(SessionStatus.COMPLETED);
        assertThat(result.overallScore()).isEqualTo(7.0);
        assertThat(result.questions()).hasSize(2);
        verify(roadmapService).syncRoadmapForUser(1L);
    }

    @Test
    void submitInterviewPreventsDuplicateSubmission() {
        InterviewSession completed = buildSession(55L, SessionStatus.COMPLETED);
        when(sessionRepository.findDetailedByIdAndUserId(55L, 1L)).thenReturn(Optional.of(completed));

        assertThatThrownBy(() -> interviewService.submitInterview(1L, 55L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("already been submitted");

        verify(answerEvaluator, never()).evaluate(any(), any());
    }

    @Test
    void getSessionRejectsUnauthorizedUserAccess() {
        when(sessionRepository.findDetailedByIdAndUserId(55L, 999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> interviewService.getSession(999L, 55L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void saveAnswerRejectsModificationAfterTimerExpired() {
        InterviewSession expired = buildSession(55L, SessionStatus.IN_PROGRESS);
        expired.setExpiresAt(LocalDateTime.now().minusMinutes(1));

        when(sessionRepository.findByIdAndUserId(55L, 1L)).thenReturn(Optional.of(expired));

        assertThatThrownBy(() -> interviewService.saveAnswer(1L, 55L, 101L, new SaveAnswerRequest("Late answer")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("expired");

        verify(answerRepository, never()).save(any());
    }

    private Question buildQuestion(Long id, String text) {
        Question q = new Question();
        q.setId(id);
        q.setTopic(topic);
        q.setRole(Role.JAVA_DEVELOPER);
        q.setDifficulty(Difficulty.BEGINNER);
        q.setQuestionText(text);
        q.setExpectedConcepts("conceptA|conceptB");
        q.setSuggestedAnswer("Suggested answer");
        return q;
    }

    private InterviewSession buildSession(Long id, SessionStatus status) {
        InterviewSession s = new InterviewSession();
        s.setId(id);
        s.setUser(user);
        s.setRole(Role.JAVA_DEVELOPER);
        s.setDifficulty(SessionDifficulty.BEGINNER);
        s.setSelectedTopics("Java Fundamentals");
        s.setTotalQuestions(2);
        s.setDurationMinutes(10);
        s.setStatus(status);
        s.setStartedAt(LocalDateTime.now().minusMinutes(5));
        s.setExpiresAt(LocalDateTime.now().plusMinutes(5));

        InterviewAnswer a1 = new InterviewAnswer();
        a1.setSession(s);
        a1.setQuestion(q1);
        a1.setQuestionOrder(1);

        InterviewAnswer a2 = new InterviewAnswer();
        a2.setSession(s);
        a2.setQuestion(q2);
        a2.setQuestionOrder(2);

        s.setAnswers(List.of(a1, a2));
        return s;
    }
}
