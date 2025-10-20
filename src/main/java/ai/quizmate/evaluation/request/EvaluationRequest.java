package ai.quizmate.evaluation.request;

import ai.quizmate.evaluation.model.EvaluationMetric;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.util.List;
import java.util.Set;

/**
 * Request for evaluating a single query.
 * 
 * Can be used in two modes:
 * 1. Fresh evaluation: Provide query details, context and answer are generated
 * 2. Pre-existing results: Provide retrievedContext and generatedAnswer, pipeline is skipped
 * 
 * @param query The user's question (REQUIRED)
 * @param source The source document to search in (REQUIRED)
 * @param numberOfQuestions Number of quiz questions to generate (only used if running pipeline)
 * @param topVectorResults Number of chunks to retrieve from Qdrant (only used if running pipeline)
 * @param retrievedContext Optional: Pre-existing retrieved context (if null, retrieval will be performed)
 * @param generatedAnswer Optional: Pre-existing generated answer (if null, generation will be performed)
 * @param metricsToEvaluate Optional set of metrics to evaluate. If null or empty, all metrics are evaluated.
 */
public record EvaluationRequest(
    @NotEmpty(message = "Query cannot be empty")
    String query,
    
    @NotEmpty(message = "Source cannot be empty")
    String source,
    
    @Positive(message = "Number of questions must be positive")
    int numberOfQuestions,
    
    @Positive(message = "Top vector results must be positive")
    int topVectorResults,
    
    // Optional: If provided, skip retrieval
    List<String> retrievedContext,
    
    // Optional: If provided, skip generation
    String generatedAnswer,
    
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
    
    /**
     * Check if this request has pre-existing results (skip pipeline).
     */
    public boolean hasPreExistingResults() {
        return retrievedContext != null && !retrievedContext.isEmpty() 
            && generatedAnswer != null && !generatedAnswer.isEmpty();
    }

}
