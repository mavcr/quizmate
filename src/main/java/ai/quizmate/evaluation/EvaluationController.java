package ai.quizmate.evaluation;

import ai.quizmate.config.QdrantProperties;
import ai.quizmate.evaluation.model.AggregateEvaluationReport;
import ai.quizmate.evaluation.model.EvaluationReport;
import ai.quizmate.evaluation.model.TestCase;
import ai.quizmate.evaluation.request.BatchEvaluationRequest;
import ai.quizmate.evaluation.request.EvaluationRequest;
import ai.quizmate.service.AugmentationService;
import ai.quizmate.service.LlmService;
import ai.quizmate.service.RetrievalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for running RAG evaluations.
 * Supports both fresh queries (runs pipeline) and pre-existing results (just evaluates).
 */
@RestController
@RequestMapping("/api/evaluation")
public class EvaluationController {
    
    private static final Logger logger = LoggerFactory.getLogger(EvaluationController.class);
    
    private final RetrievalService retrievalService;
    private final AugmentationService augmentationService;
    private final LlmService llmService;
    private final EvaluationService evaluationService;
    private final QdrantProperties qdrantProperties;
    private final ObjectMapper objectMapper;

    public EvaluationController(
        RetrievalService retrievalService,
        AugmentationService augmentationService,
        LlmService llmService,
        EvaluationService evaluationService,
        QdrantProperties qdrantProperties
    ) {
        this.retrievalService = retrievalService;
        this.augmentationService = augmentationService;
        this.llmService = llmService;
        this.evaluationService = evaluationService;
        this.qdrantProperties = qdrantProperties;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Evaluate a single query.
     * 
     * Two modes:
     * 1. Fresh evaluation: Provide query details, system runs RAG pipeline
     * 2. Pre-existing results: Provide retrievedContext and generatedAnswer, system just evaluates
     */
    @PostMapping("/evaluate-query")
    public EvaluationReport evaluateQuery(@RequestBody @Valid EvaluationRequest request) {
        try {
            List<String> context;
            String generatedAnswer;
            
            // Check if we have pre-existing results
            if (request.hasPreExistingResults()) {
                logger.info("Evaluating pre-existing results for query: {}", request.query());
                context = request.retrievedContext();
                generatedAnswer = request.generatedAnswer();
            } else {
                logger.info("Running RAG pipeline for query: {}", request.query());
                
                // 1. Retrieve context
                context = retrievalService.search(
                    qdrantProperties.getCollectionName(),
                    request.query(),
                    request.source(),
                    request.topVectorResults()
                );

                // 2. Build augmented prompt
                String prompt = augmentationService.buildPrompt(
                    request.numberOfQuestions(),
                    request.query(),
                    context
                );

                // 3. Generate answer
                generatedAnswer = llmService.askLLM(prompt);
            }

            // 4. Create test case
            TestCase testCase = TestCase.withoutGroundTruth(
                request.query(),
                context,
                generatedAnswer,
                request.source()
            );

            // 5. Evaluate with selected metrics
            return evaluationService.evaluate(testCase, request.getMetricsToEvaluate());

        } catch (Exception e) {
            throw new RuntimeException("Evaluation failed: " + e.getMessage(), e);
        }
    }

    /**
     * Evaluate a batch of requests and return aggregate statistics.
     * Automatically handles fresh queries and pre-existing results.
     */
    @PostMapping("/evaluate-batch")
    public AggregateEvaluationReport evaluateBatch(@RequestBody @Valid BatchEvaluationRequest request) {
        logger.info("Starting batch evaluation of {} requests", request.requests().size());
        
        List<EvaluationReport> individualReports = request.requests().stream()
            .map(req -> {
                // Override metrics from batch-level setting if not set in individual request
                if (req.metricsToEvaluate() == null || req.metricsToEvaluate().isEmpty()) {
                    req = new EvaluationRequest(
                        req.query(),
                        req.source(),
                        req.numberOfQuestions(),
                        req.topVectorResults(),
                        req.retrievedContext(),
                        req.generatedAnswer(),
                        request.getMetricsToEvaluate()
                    );
                }
                return evaluateQuery(req);
            })
            .toList();
        
        return AggregateEvaluationReport.from(individualReports);
    }
    
    /**
     * Same as evaluate-batch but returns individual reports instead of aggregate.
     * Useful for debugging specific test cases.
     */
    @PostMapping("/evaluate-batch-detailed")
    public List<EvaluationReport> evaluateBatchDetailed(@RequestBody @Valid BatchEvaluationRequest request) {
        return request.requests().stream()
            .map(this::evaluateQuery)
            .toList();
    }
}
