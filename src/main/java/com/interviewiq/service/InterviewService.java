package com.interviewiq.service;

import com.interviewiq.dto.interview.*;
import com.interviewiq.entity.*;
import com.interviewiq.evaluation.AnswerEvaluator;
import com.interviewiq.evaluation.EvaluationResult;
import com.interviewiq.exception.BadRequestException;
import com.interviewiq.exception.ResourceNotFoundException;
import com.interviewiq.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class InterviewService {

    private static final String DELIMITER = "|";

    private final InterviewSessionRepository sessionRepository;
    private final InterviewAnswerRepository answerRepository;
    private final QuestionRepository questionRepository;
    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    private final AnswerEvaluator answerEvaluator;
    private final RoadmapService roadmapService;

    public InterviewService(
            InterviewSessionRepository sessionRepository,
            InterviewAnswerRepository answerRepository,
            QuestionRepository questionRepository,
            TopicRepository topicRepository,
            UserRepository userRepository,
            AnswerEvaluator answerEvaluator,
            RoadmapService roadmapService) {
        this.sessionRepository = sessionRepository;
        this.answerRepository = answerRepository;
        this.questionRepository = questionRepository;
        this.topicRepository = topicRepository;
        this.userRepository = userRepository;
        this.answerEvaluator = answerEvaluator;
        this.roadmapService = roadmapService;
    }

    @Transactional
    public InterviewSessionResponse startInterview(Long userId, StartInterviewRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));

        List<Topic> selectedTopics = topicRepository.findAllById(request.topicIds());
        if (selectedTopics.isEmpty()) {
            throw new BadRequestException("Please select at least one valid topic.");
        }

        List<Long> validTopicIds = selectedTopics.stream().map(Topic::getId).toList();
        List<Question> selectedQuestions = selectQuestions(
                request.role(),
                validTopicIds,
                request.difficulty(),
                request.questionCount()
        );

        if (selectedQuestions.isEmpty()) {
            throw new BadRequestException("No questions available for the selected filters.");
        }

        int durationMinutes = request.durationMinutes() != null
                ? request.durationMinutes()
                : Math.max(5, Math.min(90, selectedQuestions.size() * 3));

        LocalDateTime now = LocalDateTime.now();

        InterviewSession session = new InterviewSession();
        session.setUser(user);
        session.setRole(request.role());
        session.setDifficulty(request.difficulty());
        session.setSelectedTopics(selectedTopics.stream().map(Topic::getName).sorted().collect(Collectors.joining(", ")));
        session.setTotalQuestions(selectedQuestions.size());
        session.setDurationMinutes(durationMinutes);
        session.setStatus(SessionStatus.IN_PROGRESS);
        session.setStartedAt(now);
        session.setExpiresAt(now.plusMinutes(durationMinutes));

        List<InterviewAnswer> answers = new ArrayList<>();
        for (int i = 0; i < selectedQuestions.size(); i++) {
            InterviewAnswer answer = new InterviewAnswer();
            answer.setSession(session);
            answer.setQuestion(selectedQuestions.get(i));
            answer.setQuestionOrder(i + 1);
            answer.setUserAnswer("");
            answers.add(answer);
        }
        session.setAnswers(answers);

        InterviewSession saved = sessionRepository.save(session);
        return toSessionResponse(saved);
    }

    @Transactional(readOnly = true)
    public InterviewSessionResponse getSession(Long userId, Long sessionId) {
        InterviewSession session = sessionRepository.findDetailedByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found."));
        return toSessionResponse(session);
    }

    @Transactional
    public SaveAnswerResponse saveAnswer(Long userId, Long sessionId, Long questionId, SaveAnswerRequest request) {
        InterviewSession session = sessionRepository.findByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found."));

        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            throw new BadRequestException("Cannot modify answers after the interview has been submitted.");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isAfter(session.getExpiresAt().plusSeconds(5))) {
            throw new BadRequestException("Interview time has expired. Please submit the session.");
        }

        InterviewAnswer answer = answerRepository.findBySessionIdAndQuestionId(sessionId, questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question does not belong to this interview session."));

        String cleaned = request.answerText() == null ? "" : request.answerText();
        answer.setUserAnswer(cleaned);
        answer.setSavedAt(now);
        answerRepository.save(answer);

        return new SaveAnswerResponse(
                sessionId,
                questionId,
                !cleaned.isBlank(),
                now
        );
    }

    @Transactional
    public InterviewResultResponse submitInterview(Long userId, Long sessionId) {
        InterviewSession session = sessionRepository.findDetailedByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found."));

        if (session.getStatus() != SessionStatus.IN_PROGRESS) {
            throw new BadRequestException("This interview session has already been submitted.");
        }

        LocalDateTime now = LocalDateTime.now();
        double totalScore = 0.0;

        for (InterviewAnswer answer : session.getAnswers()) {
            EvaluationResult result = answerEvaluator.evaluate(answer.getQuestion(), answer.getUserAnswer());

            AnswerEvaluation evaluation = new AnswerEvaluation();
            evaluation.setAnswer(answer);
            evaluation.setScore(result.score());
            evaluation.setConceptCoverageScore(result.conceptCoverageScore());
            evaluation.setKeywordRelevanceScore(result.keywordRelevanceScore());
            evaluation.setCompletenessScore(result.completenessScore());
            evaluation.setQualityScore(result.qualityScore());
            evaluation.setStrengths(String.join(DELIMITER, result.strengths()));
            evaluation.setMissingConcepts(String.join(DELIMITER, result.missingConcepts()));
            evaluation.setFeedbackSummary(result.feedbackSummary());
            evaluation.setSuggestedAnswer(result.suggestedAnswer());
            evaluation.setEvaluatorType(result.evaluatorType());
            evaluation.setEvaluatedAt(now);

            answer.setEvaluation(evaluation);
            totalScore += result.score();
        }

        int questionCount = session.getAnswers().size();
        double overallScore = questionCount > 0 ? round1(totalScore / questionCount) : 0.0;

        session.setStatus(SessionStatus.COMPLETED);
        session.setCompletedAt(now);
        session.setOverallScore(overallScore);
        session.setOverallFeedback(buildOverallFeedback(session, overallScore));

        InterviewSession saved = sessionRepository.save(session);
        roadmapService.syncRoadmapForUser(userId);

        return toResultResponse(saved);
    }

    @Transactional(readOnly = true)
    public InterviewResultResponse getResults(Long userId, Long sessionId) {
        InterviewSession session = sessionRepository.findDetailedByIdAndUserId(sessionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Interview session not found."));

        if (session.getStatus() == SessionStatus.IN_PROGRESS) {
            throw new BadRequestException("Interview results are available only after submission.");
        }

        return toResultResponse(session);
    }

    @Transactional(readOnly = true)
    public List<InterviewHistoryItemResponse> getHistory(
            Long userId,
            Role role,
            SessionDifficulty difficulty,
            SessionStatus status) {
        return sessionRepository.findHistoryByUser(userId, role, difficulty, status).stream()
                .map(InterviewService::toHistoryItem)
                .toList();
    }

    private List<Question> selectQuestions(
            Role role,
            List<Long> topicIds,
            SessionDifficulty sessionDifficulty,
            int requestedCount) {

        Difficulty exactDifficulty = sessionDifficulty == SessionDifficulty.MIXED
                ? null
                : Difficulty.valueOf(sessionDifficulty.name());

        Map<Long, Question> selectedMap = new LinkedHashMap<>();

        // Priority 1: Exact role + selected topics + selected difficulty
        List<Question> exactMatches = new ArrayList<>(
                questionRepository.findByRoleAndTopicIdsAndDifficulty(role, topicIds, exactDifficulty));
        Collections.shuffle(exactMatches);
        addUpToLimit(selectedMap, exactMatches, requestedCount);

        // Priority 2: Selected topics + selected difficulty across roles
        if (selectedMap.size() < requestedCount) {
            List<Question> topicDifficultyMatches = new ArrayList<>(
                    questionRepository.findByTopicIdsAndDifficulty(topicIds, exactDifficulty));
            Collections.shuffle(topicDifficultyMatches);
            addUpToLimit(selectedMap, topicDifficultyMatches, requestedCount);
        }

        // Priority 3: Any difficulty within selected topics
        if (selectedMap.size() < requestedCount) {
            List<Question> topicMatches = new ArrayList<>(questionRepository.findByTopicIds(topicIds));
            Collections.shuffle(topicMatches);
            addUpToLimit(selectedMap, topicMatches, requestedCount);
        }

        return new ArrayList<>(selectedMap.values());
    }

    private void addUpToLimit(Map<Long, Question> selectedMap, List<Question> candidates, int limit) {
        for (Question q : candidates) {
            if (selectedMap.size() >= limit) {
                break;
            }
            selectedMap.putIfAbsent(q.getId(), q);
        }
    }

    private String buildOverallFeedback(InterviewSession session, double overallScore) {
        long answeredCount = session.getAnswers().stream()
                .filter(a -> a.getUserAnswer() != null && !a.getUserAnswer().isBlank())
                .count();

        String tierMessage;
        if (overallScore >= 8.0) {
            tierMessage = "Excellent performance! Your answers covered core concepts clearly and accurately.";
        } else if (overallScore >= 6.5) {
            tierMessage = "Solid performance overall. Strengthening a few missing details will make your answers stand out.";
        } else if (overallScore >= 4.5) {
            tierMessage = "Moderate foundation. Focus on the missing concepts highlighted in each question and practice structured explanations.";
        } else {
            tierMessage = "Early-stage readiness. Review the suggested answers below and follow your updated Learning Roadmap.";
        }

        return String.format(
                "%s You answered %d of %d questions for the %s (%s) interview.",
                tierMessage,
                answeredCount,
                session.getTotalQuestions(),
                session.getRole().getDisplayName(),
                session.getDifficulty().getDisplayName()
        );
    }

    private InterviewSessionResponse toSessionResponse(InterviewSession session) {
        long remainingSeconds = session.getStatus() == SessionStatus.IN_PROGRESS
                ? Math.max(0L, Duration.between(LocalDateTime.now(), session.getExpiresAt()).getSeconds())
                : 0L;

        List<InterviewQuestionItemResponse> questionItems = session.getAnswers().stream()
                .sorted(Comparator.comparingInt(InterviewAnswer::getQuestionOrder))
                .map(answer -> new InterviewQuestionItemResponse(
                        answer.getQuestion().getId(),
                        answer.getQuestionOrder(),
                        answer.getQuestion().getTopic().getName(),
                        answer.getQuestion().getDifficulty(),
                        answer.getQuestion().getDifficulty().getDisplayName(),
                        answer.getQuestion().getQuestionText(),
                        answer.getUserAnswer(),
                        answer.getUserAnswer() != null && !answer.getUserAnswer().isBlank()
                ))
                .toList();

        return new InterviewSessionResponse(
                session.getId(),
                session.getRole(),
                session.getRole().getDisplayName(),
                session.getDifficulty(),
                session.getDifficulty().getDisplayName(),
                session.getSelectedTopics(),
                session.getTotalQuestions(),
                session.getDurationMinutes(),
                session.getStatus(),
                session.getStartedAt(),
                session.getExpiresAt(),
                remainingSeconds,
                questionItems
        );
    }

    private InterviewResultResponse toResultResponse(InterviewSession session) {
        LocalDateTime endTime = session.getCompletedAt() != null ? session.getCompletedAt() : LocalDateTime.now();
        long actualSeconds = Math.max(0L, Duration.between(session.getStartedAt(), endTime).getSeconds());

        List<QuestionEvaluationDetailResponse> details = session.getAnswers().stream()
                .sorted(Comparator.comparingInt(InterviewAnswer::getQuestionOrder))
                .map(answer -> {
                    AnswerEvaluation eval = answer.getEvaluation();
                    return new QuestionEvaluationDetailResponse(
                            answer.getQuestion().getId(),
                            answer.getQuestionOrder(),
                            answer.getQuestion().getTopic().getName(),
                            answer.getQuestion().getDifficulty(),
                            answer.getQuestion().getDifficulty().getDisplayName(),
                            answer.getQuestion().getQuestionText(),
                            answer.getUserAnswer(),
                            eval != null ? eval.getScore() : 0.0,
                            eval != null ? eval.getConceptCoverageScore() : 0.0,
                            eval != null ? eval.getKeywordRelevanceScore() : 0.0,
                            eval != null ? eval.getCompletenessScore() : 0.0,
                            eval != null ? eval.getQualityScore() : 0.0,
                            eval != null ? splitDelimited(eval.getStrengths()) : List.of(),
                            eval != null ? splitDelimited(eval.getMissingConcepts()) : List.of(),
                            eval != null ? eval.getFeedbackSummary() : "Evaluation unavailable.",
                            eval != null ? eval.getSuggestedAnswer() : answer.getQuestion().getSuggestedAnswer(),
                            eval != null ? eval.getEvaluatorType() : "RULE_BASED"
                    );
                })
                .toList();

        return new InterviewResultResponse(
                session.getId(),
                session.getRole(),
                session.getRole().getDisplayName(),
                session.getDifficulty(),
                session.getDifficulty().getDisplayName(),
                session.getSelectedTopics(),
                session.getTotalQuestions(),
                session.getDurationMinutes(),
                actualSeconds,
                session.getStatus(),
                session.getOverallScore(),
                session.getOverallFeedback(),
                session.getStartedAt(),
                session.getCompletedAt(),
                details
        );
    }

    public static InterviewHistoryItemResponse toHistoryItem(InterviewSession session) {
        return new InterviewHistoryItemResponse(
                session.getId(),
                session.getRole(),
                session.getRole().getDisplayName(),
                session.getDifficulty(),
                session.getDifficulty().getDisplayName(),
                session.getSelectedTopics(),
                session.getTotalQuestions(),
                session.getDurationMinutes(),
                session.getStatus(),
                session.getOverallScore(),
                session.getStartedAt(),
                session.getCompletedAt()
        );
    }

    private List<String> splitDelimited(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split("\\|"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
