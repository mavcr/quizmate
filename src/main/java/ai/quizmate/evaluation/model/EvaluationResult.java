package ai.quizmate.evaluation.model;

/**
 * Result of an LLM-as-a-judge evaluation for a single metric.
 * 
 * @param metric The metric being evaluated
 * @param score Numeric score (typically 1-5, where 5 is best)
 * @param reasoning The LLM's explanation for the score
 * @param passed Whether the evaluation passed a threshold (optional)
 */
public record EvaluationResult(
    EvaluationMetric metric,
    int score,
    String reasoning,
    boolean passed
) {
    /**
     * Create a result with automatic pass/fail based on threshold.
     */
    public static EvaluationResult of(EvaluationMetric metric, int score, String reasoning, int passThreshold) {
        return new EvaluationResult(metric, score, reasoning, score >= passThreshold);
    }
    
    /**
     * Create a result without pass/fail determination.
     */
    public static EvaluationResult of(EvaluationMetric metric, int score, String reasoning) {
        return new EvaluationResult(metric, score, reasoning, false);
    }
}
