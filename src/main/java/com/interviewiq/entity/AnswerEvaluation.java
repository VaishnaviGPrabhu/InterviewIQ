package com.interviewiq.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "answer_evaluations")
public class AnswerEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "answer_id", nullable = false, unique = true)
    private InterviewAnswer answer;

    @Column(nullable = false)
    private Double score;

    @Column(name = "concept_coverage_score", nullable = false)
    private Double conceptCoverageScore;

    @Column(name = "keyword_relevance_score", nullable = false)
    private Double keywordRelevanceScore;

    @Column(name = "completeness_score", nullable = false)
    private Double completenessScore;

    @Column(name = "quality_score", nullable = false)
    private Double qualityScore;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String strengths;

    @Column(name = "missing_concepts", nullable = false, columnDefinition = "TEXT")
    private String missingConcepts;

    @Column(name = "feedback_summary", nullable = false, columnDefinition = "TEXT")
    private String feedbackSummary;

    @Column(name = "suggested_answer", nullable = false, columnDefinition = "TEXT")
    private String suggestedAnswer;

    @Column(name = "evaluator_type", nullable = false, length = 30)
    private String evaluatorType = "RULE_BASED";

    @Column(name = "evaluated_at", nullable = false)
    private LocalDateTime evaluatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.evaluatedAt == null) {
            this.evaluatedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public InterviewAnswer getAnswer() {
        return answer;
    }

    public void setAnswer(InterviewAnswer answer) {
        this.answer = answer;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }

    public Double getConceptCoverageScore() {
        return conceptCoverageScore;
    }

    public void setConceptCoverageScore(Double conceptCoverageScore) {
        this.conceptCoverageScore = conceptCoverageScore;
    }

    public Double getKeywordRelevanceScore() {
        return keywordRelevanceScore;
    }

    public void setKeywordRelevanceScore(Double keywordRelevanceScore) {
        this.keywordRelevanceScore = keywordRelevanceScore;
    }

    public Double getCompletenessScore() {
        return completenessScore;
    }

    public void setCompletenessScore(Double completenessScore) {
        this.completenessScore = completenessScore;
    }

    public Double getQualityScore() {
        return qualityScore;
    }

    public void setQualityScore(Double qualityScore) {
        this.qualityScore = qualityScore;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getMissingConcepts() {
        return missingConcepts;
    }

    public void setMissingConcepts(String missingConcepts) {
        this.missingConcepts = missingConcepts;
    }

    public String getFeedbackSummary() {
        return feedbackSummary;
    }

    public void setFeedbackSummary(String feedbackSummary) {
        this.feedbackSummary = feedbackSummary;
    }

    public String getSuggestedAnswer() {
        return suggestedAnswer;
    }

    public void setSuggestedAnswer(String suggestedAnswer) {
        this.suggestedAnswer = suggestedAnswer;
    }

    public String getEvaluatorType() {
        return evaluatorType;
    }

    public void setEvaluatorType(String evaluatorType) {
        this.evaluatorType = evaluatorType;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public void setEvaluatedAt(LocalDateTime evaluatedAt) {
        this.evaluatedAt = evaluatedAt;
    }
}
