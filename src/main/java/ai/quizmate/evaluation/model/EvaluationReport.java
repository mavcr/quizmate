package ai.quizmate.evaluation.model;

import java.util.List;

/**
 * Complete evaluation report for a test case.
 * Contains all metric scores and an overall assessment.
 * 
 * @param testCase The test case that was evaluated
 * @param results Individual evaluation results for each metric
 * @param overallScore Average score across all metrics
 * @param overallPassed Whether all metrics passed their thresholds
 */
public record EvaluationReport(
    TestCase testCase,
    List<EvaluationResult> results,
    double overallScore,
    boolean overallPassed
) {
    /**
     * Calculate overall score and pass status from individual results.
     */
    public static EvaluationReport from(TestCase testCase, List<EvaluationResult> results) {
        double avgScore = results.stream()
            .mapToInt(EvaluationResult::score)
            .average()
            .orElse(0.0);
            
        boolean allPassed = results.stream()
            .allMatch(EvaluationResult::passed);
            
        return new EvaluationReport(testCase, results, avgScore, allPassed);
    }

}
