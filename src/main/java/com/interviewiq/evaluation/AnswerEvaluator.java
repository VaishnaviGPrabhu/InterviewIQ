package com.interviewiq.evaluation;

import com.interviewiq.entity.Question;

/**
 * Strategy interface for evaluating a candidate's answer to an interview question.
 * Future external AI evaluators (such as a Gemini API implementation) can implement
 * this interface and be swapped in without changing controllers or interview workflows.
 */
public interface AnswerEvaluator {

    EvaluationResult evaluate(Question question, String userAnswer);
}
