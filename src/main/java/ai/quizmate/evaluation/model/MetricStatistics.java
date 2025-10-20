package ai.quizmate.evaluation.model;

/**
 * Statistical summary for a single metric across multiple test cases.
 * 
 * @param metric The evaluation metric
 * @param average Average score across all test cases
 * @param min Minimum score observed
 * @param max Maximum score observed
 * @param standardDeviation Standard deviation of scores
 * @param passRate Percentage of test cases that passed the threshold (0.0 - 1.0)
 * @param totalCases Total number of test cases evaluated
 */
public record MetricStatistics(
    EvaluationMetric metric,
    double average,
    int min,
    int max,
    double standardDeviation,
    double passRate,
    int totalCases
) { }
