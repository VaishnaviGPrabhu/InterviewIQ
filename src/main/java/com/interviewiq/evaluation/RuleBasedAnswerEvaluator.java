package com.interviewiq.evaluation;

import com.interviewiq.entity.Difficulty;
import com.interviewiq.entity.Question;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

/**
 * Deterministic, rubric-based Java answer evaluator.
 * Scores answers across four transparent dimensions:
 * 1. Expected Concept Coverage (0.0 - 5.0)
 * 2. Relevant Domain Keywords (0.0 - 2.0)
 * 3. Answer Completeness (0.0 - 1.5)
 * 4. Explanation Quality & Clarity (0.0 - 1.5)
 */
@Service
public class RuleBasedAnswerEvaluator implements AnswerEvaluator {

    private static final String EVALUATOR_TYPE = "RULE_BASED";
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9\\s#+.-]");
    private static final Pattern SENTENCE_SPLIT = Pattern.compile("[.!?\\n]+");

    private static final Set<String> STOP_WORDS = Set.of(
            "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with",
            "by", "from", "as", "is", "are", "was", "were", "be", "been", "being", "have", "has",
            "had", "do", "does", "did", "can", "could", "will", "would", "should", "may", "might",
            "this", "that", "these", "those", "it", "its", "they", "them", "their", "we", "you",
            "your", "our", "vs", "versus", "into", "over", "under", "than", "then", "also", "such",
            "more", "most", "other", "some", "each", "only", "very", "not", "no", "if", "when",
            "where", "which", "who", "what", "why", "how", "about", "through", "between", "within",
            "used", "use", "using", "uses", "allows", "allow", "called", "make", "makes"
    );

    private static final Set<String> EXPLANATORY_CONNECTORS = Set.of(
            "because", "therefore", "since", "however", "whereas", "while", "although",
            "example", "instance", "specifically", "ensures", "prevents", "allows",
            "instead", "consequently", "meanwhile", "additionally", "thus"
    );

    @Override
    public EvaluationResult evaluate(Question question, String userAnswer) {
        List<String> expectedConcepts = parseExpectedConcepts(question.getExpectedConcepts());
        String cleanAnswer = userAnswer == null ? "" : userAnswer.trim();

        if (cleanAnswer.isEmpty()) {
            return new EvaluationResult(
                    0.0, 0.0, 0.0, 0.0, 0.0,
                    List.of("No answer was submitted for this question."),
                    expectedConcepts,
                    "No answer was provided. Review the expected concepts and suggested answer to prepare a structured response.",
                    question.getSuggestedAnswer(),
                    EVALUATOR_TYPE
            );
        }

        List<String> answerTokens = tokenize(cleanAnswer);
        List<String> meaningfulAnswerTokens = answerTokens.stream()
                .filter(t -> !STOP_WORDS.contains(t) && t.length() > 1)
                .toList();

        if (meaningfulAnswerTokens.size() < 3) {
            return new EvaluationResult(
                    0.5, 0.0, 0.0, 0.2, 0.3,
                    List.of("Attempted a brief response, but insufficient technical detail was provided."),
                    expectedConcepts,
                    "Your response is too brief to demonstrate understanding. Aim for a clear multi-sentence explanation covering key concepts.",
                    question.getSuggestedAnswer(),
                    EVALUATOR_TYPE
            );
        }

        Set<String> uniqueAnswerTokens = new HashSet<>(answerTokens);
        Set<String> uniqueMeaningfulTokens = new HashSet<>(meaningfulAnswerTokens);
        String normalizedAnswerText = " " + String.join(" ", answerTokens) + " ";

        // 1. Expected Concept Coverage (0 - 5.0)
        List<String> matchedConcepts = new ArrayList<>();
        List<String> missingConcepts = new ArrayList<>();

        for (String concept : expectedConcepts) {
            if (isConceptCovered(concept, normalizedAnswerText, uniqueAnswerTokens)) {
                matchedConcepts.add(concept);
            } else {
                missingConcepts.add(concept);
            }
        }

        double conceptRatio = expectedConcepts.isEmpty()
                ? 0.0
                : (double) matchedConcepts.size() / expectedConcepts.size();
        double conceptCoverageScore = round1(5.0 * conceptRatio);

        // 2. Relevant Domain Keyword Coverage (0 - 2.0) with anti-stuffing guard
        Set<String> referenceKeywords = extractDomainKeywords(question);
        long matchedKeywordCount = referenceKeywords.stream()
                .filter(kw -> containsTokenOrStem(kw, uniqueMeaningfulTokens))
                .count();

        double keywordRatio = referenceKeywords.isEmpty()
                ? 0.0
                : Math.min(1.0, (double) matchedKeywordCount / Math.min(referenceKeywords.size(), 12));

        double lexicalDiversity = answerTokens.isEmpty()
                ? 0.0
                : (double) uniqueAnswerTokens.size() / answerTokens.size();

        boolean looksLikeKeywordStuffing = isKeywordStuffing(answerTokens, uniqueAnswerTokens, cleanAnswer);
        double keywordRelevanceScore = round1(2.0 * keywordRatio * (looksLikeKeywordStuffing ? 0.45 : 1.0));

        // 3. Completeness relative to difficulty (0 - 1.5)
        int targetWords = targetMeaningfulWords(question.getDifficulty());
        double lengthRatio = Math.min(1.0, (double) meaningfulAnswerTokens.size() / targetWords);
        double completenessScore = round1(1.5 * lengthRatio);

        // 4. Basic Explanation Quality & Structure (0 - 1.5)
        double qualityScore = calculateQualityScore(cleanAnswer, answerTokens, lexicalDiversity, looksLikeKeywordStuffing);

        // Anti-gaming normalization: irrelevant essays or keyword lists cannot score high
        double rawTotal = conceptCoverageScore + keywordRelevanceScore + completenessScore + qualityScore;
        if (matchedConcepts.isEmpty()) {
            if (keywordRatio < 0.15) {
                rawTotal = Math.min(rawTotal, 2.0);
            } else {
                rawTotal = Math.min(rawTotal, 3.5);
            }
        } else if (looksLikeKeywordStuffing) {
            rawTotal = Math.min(rawTotal, 4.5);
        }

        double finalScore = round1(Math.max(0.0, Math.min(10.0, rawTotal)));

        List<String> strengths = buildStrengths(matchedConcepts, completenessScore, qualityScore, looksLikeKeywordStuffing);
        String feedbackSummary = buildFeedbackSummary(finalScore, matchedConcepts.size(), expectedConcepts.size(), looksLikeKeywordStuffing);

        return new EvaluationResult(
                finalScore,
                conceptCoverageScore,
                keywordRelevanceScore,
                completenessScore,
                qualityScore,
                strengths,
                missingConcepts,
                feedbackSummary,
                question.getSuggestedAnswer(),
                EVALUATOR_TYPE
        );
    }

    private List<String> parseExpectedConcepts(String rawConcepts) {
        if (rawConcepts == null || rawConcepts.isBlank()) {
            return List.of();
        }
        return Arrays.stream(rawConcepts.split("\\|"))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }

    private boolean isConceptCovered(String concept, String normalizedAnswerText, Set<String> uniqueAnswerTokens) {
        String normalizedConcept = normalizeText(concept);
        if (normalizedConcept.isEmpty()) {
            return false;
        }
        if (normalizedAnswerText.contains(" " + normalizedConcept + " ")) {
            return true;
        }

        List<String> conceptTokens = tokenize(concept).stream()
                .filter(t -> !STOP_WORDS.contains(t) && t.length() > 1)
                .toList();

        if (conceptTokens.isEmpty()) {
            return false;
        }

        long matchedTokens = conceptTokens.stream()
                .filter(token -> containsTokenOrStem(token, uniqueAnswerTokens))
                .count();

        double requiredMatchRatio = conceptTokens.size() <= 2 ? 0.5 : 0.6;
        return ((double) matchedTokens / conceptTokens.size()) >= requiredMatchRatio;
    }

    private boolean containsTokenOrStem(String target, Set<String> answerTokens) {
        if (answerTokens.contains(target)) {
            return true;
        }
        if (target.length() >= 5) {
            String stem = target.substring(0, Math.min(target.length() - 1, 6));
            for (String token : answerTokens) {
                if (token.startsWith(stem) || (token.length() >= 5 && target.startsWith(token.substring(0, Math.min(token.length() - 1, 6))))) {
                    return true;
                }
            }
        }
        return false;
    }

    private Set<String> extractDomainKeywords(Question question) {
        Set<String> keywords = new LinkedHashSet<>();
        for (String token : tokenize(question.getExpectedConcepts() + " " + question.getSuggestedAnswer())) {
            if (!STOP_WORDS.contains(token) && token.length() >= 4) {
                keywords.add(token);
            }
        }
        return keywords;
    }

    private boolean isKeywordStuffing(List<String> allTokens, Set<String> uniqueTokens, String rawAnswer) {
        if (allTokens.size() >= 16) {
            double diversity = (double) uniqueTokens.size() / allTokens.size();
            if (diversity < 0.42) {
                return true;
            }
        }
        long stopWordCount = allTokens.stream().filter(STOP_WORDS::contains).count();
        double stopWordRatio = allTokens.isEmpty() ? 0.0 : (double) stopWordCount / allTokens.size();
        // Pure comma/space-separated keyword lists typically lack natural grammar/stop words
        return allTokens.size() >= 10 && stopWordRatio < 0.12 && !rawAnswer.contains(".");
    }

    private int targetMeaningfulWords(Difficulty difficulty) {
        return switch (difficulty) {
            case BEGINNER -> 20;
            case INTERMEDIATE -> 30;
            case ADVANCED -> 40;
        };
    }

    private double calculateQualityScore(
            String rawAnswer,
            List<String> answerTokens,
            double lexicalDiversity,
            boolean looksLikeKeywordStuffing) {

        if (looksLikeKeywordStuffing) {
            return 0.3;
        }

        double score = 0.0;

        long sentenceCount = Arrays.stream(SENTENCE_SPLIT.split(rawAnswer))
                .map(String::trim)
                .filter(s -> s.length() > 10)
                .count();
        if (sentenceCount >= 2) {
            score += 0.6;
        } else if (sentenceCount == 1) {
            score += 0.3;
        }

        boolean hasExplanatoryConnector = answerTokens.stream().anyMatch(EXPLANATORY_CONNECTORS::contains);
        if (hasExplanatoryConnector) {
            score += 0.5;
        }

        if (lexicalDiversity >= 0.55) {
            score += 0.4;
        } else if (lexicalDiversity >= 0.40) {
            score += 0.2;
        }

        return round1(Math.min(1.5, score));
    }

    private List<String> buildStrengths(
            List<String> matchedConcepts,
            double completenessScore,
            double qualityScore,
            boolean looksLikeKeywordStuffing) {

        List<String> strengths = new ArrayList<>();
        if (!matchedConcepts.isEmpty()) {
            strengths.add("Covered key concept(s): " + String.join(", ", matchedConcepts));
        }
        if (completenessScore >= 1.1) {
            strengths.add("Provided thorough explanation depth appropriate for the difficulty level.");
        }
        if (qualityScore >= 1.0 && !looksLikeKeywordStuffing) {
            strengths.add("Clear, well-structured technical explanation.");
        }
        if (strengths.isEmpty()) {
            strengths.add("Submitted a response, though core expected concepts were missing.");
        }
        return strengths;
    }

    private String buildFeedbackSummary(double score, int matchedCount, int totalConcepts, boolean stuffing) {
        if (stuffing) {
            return String.format(
                    "Score %.1f/10. Your response appears to list keywords or repeat terms without explaining how the concepts work together. Write complete sentences with clear reasoning.",
                    score);
        }
        if (score >= 8.0) {
            return String.format(
                    "Strong answer (%.1f/10). You addressed %d of %d expected concepts with solid technical clarity.",
                    score, matchedCount, totalConcepts);
        }
        if (score >= 5.5) {
            return String.format(
                    "Good foundation (%.1f/10). You covered %d of %d expected concepts. Review the missing concepts below to make your answer interview-ready.",
                    score, matchedCount, totalConcepts);
        }
        return String.format(
                "Needs improvement (%.1f/10). Only %d of %d expected concepts were clearly explained. Study the suggested answer and focus on the missing concepts.",
                score, matchedCount, totalConcepts);
    }

    private String normalizeText(String input) {
        return NON_ALPHANUMERIC.matcher(input.toLowerCase(Locale.ROOT)).replaceAll(" ").trim();
    }

    private List<String> tokenize(String input) {
        String normalized = normalizeText(input);
        if (normalized.isEmpty()) {
            return List.of();
        }
        return Arrays.stream(normalized.split("\\s+"))
                .filter(s -> !s.isBlank())
                .toList();
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
