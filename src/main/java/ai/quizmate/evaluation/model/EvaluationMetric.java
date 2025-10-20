package ai.quizmate.evaluation.model;

/**
 * Evaluation metrics for RAG system quality assessment.
 */
public enum EvaluationMetric {
    /**
     * Faithfulness/Groundedness: Does the generated answer stay true to the retrieved context?
     * Checks if the answer contains hallucinations or unsupported claims.
     */
    FAITHFULNESS,
    
    /**
     * Answer Relevance: Does the answer actually address the user's query?
     * Checks if the response is on-topic and useful.
     */
    ANSWER_RELEVANCE,
    
    /**
     * Context Relevance: Are the retrieved chunks relevant to the query?
     * Checks retrieval quality before generation.
     */
    CONTEXT_RELEVANCE,
    
    /**
     * Answer Quality: Is the answer well-structured, complete, and coherent?
     * Checks overall quality of the generated response.
     */
    ANSWER_QUALITY
}
