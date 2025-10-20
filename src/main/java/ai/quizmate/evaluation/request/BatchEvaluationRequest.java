package ai.quizmate.evaluation.request;

import ai.quizmate.evaluation.model.EvaluationMetric;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.Set;

/**
 * Request for batch evaluation.
 * 
 * @param requests List of evaluation requests to process
 * @param metricsToEvaluate Optional set of metrics to evaluate. If null or empty, all metrics are evaluated.
 */
public record BatchEvaluationRequest(
    @NotEmpty(message = "Requests cannot be empty")
    List<EvaluationRequest> requests,
    
    Set<EvaluationMetric> metricsToEvaluate
) {
    /**
     * Returns the metrics to evaluate, defaulting to all metrics if none specified.
     */
    public Set<EvaluationMetric> getMetricsToEvaluate() {
        if (metricsToEvaluate == null || metricsToEvaluate.isEmpty()) {
            return Set.of(EvaluationMetric.values());
        }
        return metricsToEvaluate;
    }
}
