package com.interviewiq.evaluation;

import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Question;
import com.interviewiq.entity.Role;
import com.interviewiq.entity.Topic;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RuleBasedAnswerEvaluatorTest {

    private RuleBasedAnswerEvaluator evaluator;
    private Question oopQuestion;

    @BeforeEach
    void setUp() {
        evaluator = new RuleBasedAnswerEvaluator();

        Topic topic = new Topic();
        topic.setId(2L);
        topic.setName("Object-Oriented Programming");
        topic.setSlug("oop");

        oopQuestion = new Question();
        oopQuestion.setId(10L);
        oopQuestion.setTopic(topic);
        oopQuestion.setRole(Role.JAVA_DEVELOPER);
        oopQuestion.setDifficulty(Difficulty.BEGINNER);
        oopQuestion.setQuestionText("Explain the four core pillars of Object-Oriented Programming.");
        oopQuestion.setExpectedConcepts("Encapsulation|Inheritance|Polymorphism|Abstraction|data hiding");
        oopQuestion.setSuggestedAnswer(
                "Encapsulation bundles data and methods for data hiding. Inheritance enables code reuse across subclasses. "
                        + "Polymorphism allows one interface to support multiple forms via overriding. "
                        + "Abstraction hides complex implementation details behind clean interfaces.");
    }

    @Test
    void blankAnswerReceivesZeroScoreAndListsAllMissingConcepts() {
        EvaluationResult result = evaluator.evaluate(oopQuestion, "   ");

        assertThat(result.score()).isEqualTo(0.0);
        assertThat(result.missingConcepts()).containsExactly(
                "Encapsulation", "Inheritance", "Polymorphism", "Abstraction", "data hiding");
        assertThat(result.evaluatorType()).isEqualTo("RULE_BASED");
    }

    @Test
    void comprehensiveAnswerScoresHighAndIdentifiesStrengths() {
        String strongAnswer = """
                Object-Oriented Programming is built on four pillars. First, Encapsulation bundles fields and methods
                inside a class and enforces data hiding using private access modifiers. Second, Inheritance allows a
                subclass to reuse properties from a parent class. Third, Polymorphism lets different classes respond to
                the same method call through overriding, because runtime dispatch selects the right behavior. Finally,
                Abstraction exposes essential contracts through interfaces while hiding internal details.
                """;

        EvaluationResult result = evaluator.evaluate(oopQuestion, strongAnswer);

        assertThat(result.score()).isGreaterThanOrEqualTo(8.0);
        assertThat(result.conceptCoverageScore()).isEqualTo(5.0);
        assertThat(result.missingConcepts()).isEmpty();
        assertThat(result.strengths()).anyMatch(s -> s.contains("Encapsulation"));
    }

    @Test
    void partialAnswerReceivesModerateScoreAndFlagsMissingConcepts() {
        String partialAnswer = """
                Encapsulation protects class fields by making them private and providing getter methods for data hiding.
                Inheritance lets a child class extend a parent class to reuse existing methods.
                """;

        EvaluationResult result = evaluator.evaluate(oopQuestion, partialAnswer);

        assertThat(result.score()).isBetween(3.5, 7.5);
        assertThat(result.missingConcepts()).contains("Polymorphism", "Abstraction");
    }

    @Test
    void keywordStuffingWithoutExplanationDoesNotEarnHighScore() {
        String stuffed = "encapsulation inheritance polymorphism abstraction encapsulation inheritance polymorphism abstraction data hiding";

        EvaluationResult result = evaluator.evaluate(oopQuestion, stuffed);

        assertThat(result.score()).isLessThanOrEqualTo(4.5);
        assertThat(result.feedbackSummary()).contains("list keywords");
    }

    @Test
    void longIrrelevantAnswerIsCappedLow() {
        String irrelevant = """
                Databases store relational tables across multiple servers using network protocols and binary storage engines.
                Users connect over TCP sockets and inspect log files to monitor disk throughput and memory utilization
                throughout normal daily operations across distributed enterprise clusters.
                """;

        EvaluationResult result = evaluator.evaluate(oopQuestion, irrelevant);

        assertThat(result.score()).isLessThanOrEqualTo(3.5);
        assertThat(result.conceptCoverageScore()).isEqualTo(0.0);
    }
}
