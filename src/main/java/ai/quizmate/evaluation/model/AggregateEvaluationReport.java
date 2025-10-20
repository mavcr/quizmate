package ai.quizmate.evaluation.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregate evaluation report summarizing results across multiple test cases.
 * This is what you use for production RAG system assessment.
 * 
 * @param individualReports List of all individual evaluation reports
 * @param aggregateMetrics Statistics per metric across all test cases
 * @param overallAverage Average score across all metrics and all test cases
 * @param overallPassRate Percentage of test cases where ALL metrics passed
 * @param totalTestCases Total number of test cases evaluated
 * @param metricsEvaluated Which metrics were evaluated
 */
public record AggregateEvaluationReport(
    List<EvaluationReport> individualReports,
    Map<EvaluationMetric, MetricStatistics> aggregateMetrics,
    double overallAverage,
    double overallPassRate,
    int totalTestCases,
    Set<EvaluationMetric> metricsEvaluated
) {
    
    /**
     * Create an aggregate report from a list of individual reports.
     */
    public static AggregateEvaluationReport from(List<EvaluationReport> reports) {
        if (reports == null || reports.isEmpty()) {
            throw new IllegalArgumentException("Cannot create aggregate report from empty list");
        }
        
        int totalTestCases = reports.size();
        
        // Determine which metrics were evaluated
        Set<EvaluationMetric> metricsEvaluated = reports.get(0).results().stream()
            .map(EvaluationResult::metric)
            .collect(Collectors.toSet());
        
        // Calculate statistics for each metric
        Map<EvaluationMetric, MetricStatistics> aggregateMetrics = new HashMap<>();
        for (EvaluationMetric metric : metricsEvaluated) {
            aggregateMetrics.put(metric, calculateMetricStatistics(reports, metric));
        }
        
        // Calculate overall metrics
        double overallAverage = aggregateMetrics.values().stream()
            .mapToDouble(MetricStatistics::average)
            .average()
            .orElse(0.0);
        
        // Overall pass rate: percentage of test cases where ALL metrics passed
        long passedCases = reports.stream()
            .filter(EvaluationReport::overallPassed)
            .count();
        double overallPassRate = (double) passedCases / totalTestCases;
        
        return new AggregateEvaluationReport(
            reports,
            aggregateMetrics,
            overallAverage,
            overallPassRate,
            totalTestCases,
            metricsEvaluated
        );
    }

    /**
     * Calculate statistics for a specific metric across all test cases.
     */
    private static MetricStatistics calculateMetricStatistics(
        List<EvaluationReport> reports,
        EvaluationMetric metric
    ) {
        // Extract scores for this metric from all reports
        List<Integer> scores = reports.stream()
            .flatMap(report -> report.results().stream())
            .filter(result -> result.metric() == metric)
            .map(EvaluationResult::score)
            .toList();
        
        if (scores.isEmpty()) {
            throw new IllegalStateException("No scores found for metric: " + metric);
        }
        
        // Calculate statistics
        double average = scores.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        int min = scores.stream().mapToInt(Integer::intValue).min().orElse(0);
        int max = scores.stream().mapToInt(Integer::intValue).max().orElse(0);
        
        // Calculate standard deviation
        double variance = scores.stream()
            .mapToDouble(score -> Math.pow(score - average, 2))
            .average()
            .orElse(0.0);
        double standardDeviation = Math.sqrt(variance);
        
        // Calculate pass rate
        long passedCount = reports.stream()
            .flatMap(report -> report.results().stream())
            .filter(result -> result.metric() == metric)
            .filter(EvaluationResult::passed)
            .count();
        double passRate = (double) passedCount / scores.size();
        
        return new MetricStatistics(
            metric,
            average,
            min,
            max,
            standardDeviation,
            passRate,
            scores.size()
        );
    }

}
