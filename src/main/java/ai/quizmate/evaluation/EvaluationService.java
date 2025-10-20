package ai.quizmate.evaluation;

import ai.quizmate.config.EvaluationProperties;
import ai.quizmate.evaluation.model.*;
import ai.quizmate.service.LlmService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Service for evaluating RAG system quality using LLM-as-a-judge approach.
 * 
 * Uses a (typically more capable) LLM to evaluate the quality of generated answers
 * across multiple dimensions: faithfulness, relevance, quality, etc.
 */
@Service
public class EvaluationService {

    private final LlmService llmService;
    private final EvaluationProperties properties;
    private final ObjectMapper objectMapper;

    public EvaluationService(LlmService llmService, EvaluationProperties properties) {
        this.llmService = llmService;
        this.properties = properties;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Evaluate a test case across all metrics.
     */
    public EvaluationReport evaluate(TestCase testCase) {
        return evaluate(testCase, Set.of(EvaluationMetric.values()));
    }

    /**
     * Evaluate a test case with configurable metrics.
     * 
     * @param testCase The test case to evaluate
     * @param metricsToEvaluate Set of metrics to evaluate (must not be empty)
     * @return Evaluation report containing only the requested metrics
     */
    public EvaluationReport evaluate(TestCase testCase, Set<EvaluationMetric> metricsToEvaluate) {
        if (metricsToEvaluate == null || metricsToEvaluate.isEmpty()) {
            throw new IllegalArgumentException("At least one metric must be specified");
        }
        
        List<EvaluationResult> results = new ArrayList<>();
        
        // Evaluate only the requested metrics
        if (metricsToEvaluate.contains(EvaluationMetric.FAITHFULNESS)) {
            results.add(evaluateFaithfulness(testCase));
        }
        if (metricsToEvaluate.contains(EvaluationMetric.ANSWER_RELEVANCE)) {
            results.add(evaluateAnswerRelevance(testCase));
        }
        if (metricsToEvaluate.contains(EvaluationMetric.CONTEXT_RELEVANCE)) {
            results.add(evaluateContextRelevance(testCase));
        }
        if (metricsToEvaluate.contains(EvaluationMetric.ANSWER_QUALITY)) {
            results.add(evaluateAnswerQuality(testCase));
        }
        
        return EvaluationReport.from(testCase, results);
    }

    /**
     * Evaluate FAITHFULNESS: Does the answer stay true to the retrieved context?
     */
    private EvaluationResult evaluateFaithfulness(TestCase testCase) {
        String prompt = buildFaithfulnessPrompt(
            testCase.generatedAnswer(),
            testCase.retrievedContext()
        );
        
        return executeJudgment(EvaluationMetric.FAITHFULNESS, prompt);
    }

    /**
     * Evaluate ANSWER RELEVANCE: Does the answer address the query?
     */
    private EvaluationResult evaluateAnswerRelevance(TestCase testCase) {
        String prompt = buildAnswerRelevancePrompt(
            testCase.query(),
            testCase.generatedAnswer()
        );
        
        return executeJudgment(EvaluationMetric.ANSWER_RELEVANCE, prompt);
    }

    /**
     * Evaluate CONTEXT RELEVANCE: Are retrieved chunks relevant to the query?
     */
    private EvaluationResult evaluateContextRelevance(TestCase testCase) {
        String prompt = buildContextRelevancePrompt(
            testCase.query(),
            testCase.retrievedContext()
        );
        
        return executeJudgment(EvaluationMetric.CONTEXT_RELEVANCE, prompt);
    }

    /**
     * Evaluate ANSWER QUALITY: Is the answer well-structured and complete?
     */
    private EvaluationResult evaluateAnswerQuality(TestCase testCase) {
        String prompt = buildAnswerQualityPrompt(
            testCase.query(),
            testCase.generatedAnswer()
        );
        
        return executeJudgment(EvaluationMetric.ANSWER_QUALITY, prompt);
    }

    // ==================== PROMPT BUILDERS ====================
    
    private String buildFaithfulnessPrompt(String answer, List<String> context) {
        String contextStr = String.join("\n\n", context);
        
        return """
            You are an expert evaluator assessing the FAITHFULNESS of an AI-generated answer.
            
            Faithfulness measures whether the answer is grounded in and supported by the provided context.
            Score from 1-5 where:
            - 5: All claims are fully supported by the context
            - 4: Most claims supported, minor unsupported details
            - 3: Some claims supported, some hallucinations or assumptions
            - 2: Many unsupported claims or significant hallucinations
            - 1: Answer contains mostly fabricated or unsupported information
            
            CONTEXT:
            %s
            
            GENERATED ANSWER:
            %s
            
            Evaluate the faithfulness and respond ONLY with valid JSON:
            {
              "score": <1-5>,
              "reasoning": "<brief explanation of the score>"
            }
            """.formatted(contextStr, answer);
    }

    private String buildAnswerRelevancePrompt(String query, String answer) {
        return """
            You are an expert evaluator assessing the RELEVANCE of an AI-generated answer to a query.
            
            Answer Relevance measures how well the answer addresses the specific question asked.
            Score from 1-5 where:
            - 5: Directly and comprehensively answers the query
            - 4: Answers most aspects of the query
            - 3: Partially answers but misses key aspects
            - 2: Tangentially related but doesn't answer the query
            - 1: Completely off-topic or irrelevant
            
            QUERY:
            %s
            
            GENERATED ANSWER:
            %s
            
            Evaluate the answer relevance and respond ONLY with valid JSON:
            {
              "score": <1-5>,
              "reasoning": "<brief explanation of the score>"
            }
            """.formatted(query, answer);
    }

    private String buildContextRelevancePrompt(String query, List<String> context) {
        String contextStr = String.join("\n\n", context);
        
        return """
            You are an expert evaluator assessing the RELEVANCE of retrieved context to a query.
            
            Context Relevance measures how useful the retrieved chunks are for answering the query.
            Score from 1-5 where:
            - 5: All chunks highly relevant, contain needed information
            - 4: Most chunks relevant and useful
            - 3: Some relevant chunks, some irrelevant
            - 2: Mostly irrelevant chunks
            - 1: Completely irrelevant context
            
            QUERY:
            %s
            
            RETRIEVED CONTEXT:
            %s
            
            Evaluate the context relevance and respond ONLY with valid JSON:
            {
              "score": <1-5>,
              "reasoning": "<brief explanation of the score>"
            }
            """.formatted(query, contextStr);
    }

    private String buildAnswerQualityPrompt(String query, String answer) {
        return """
            You are an expert evaluator assessing the QUALITY of an AI-generated answer.
            
            Answer Quality measures completeness, coherence, clarity, and structure.
            Score from 1-5 where:
            - 5: Excellent - clear, complete, well-structured, professional
            - 4: Good - mostly clear and complete with minor issues
            - 3: Adequate - understandable but with gaps or unclear parts
            - 2: Poor - incomplete, confusing, or poorly structured
            - 1: Very Poor - incoherent, severely incomplete, or unusable
            
            QUERY:
            %s
            
            GENERATED ANSWER:
            %s
            
            Evaluate the answer quality and respond ONLY with valid JSON:
            {
              "score": <1-5>,
              "reasoning": "<brief explanation of the score>"
            }
            """.formatted(query, answer);
    }

    // ==================== EXECUTION ====================
    
    /**
     * Execute a judgment by calling the LLM judge and parsing the response.
     */
    private EvaluationResult executeJudgment(EvaluationMetric metric, String prompt) {
        try {
            // Call the judge model
            String response = llmService.askLLM(
                prompt,
                properties.getJudgeModelEnum(),
                500L  // Shorter responses for evaluation
            );
            
            // Parse JSON response
            JsonNode json = objectMapper.readTree(response);
            int score = json.get("score").asInt();
            String reasoning = json.get("reasoning").asText();

            return EvaluationResult.of(metric, score, reasoning, properties.getPassThreshold());
            
        } catch (Exception e) {
            // Return a failure score
            return EvaluationResult.of(
                metric,
                1,
                "Evaluation failed: " + e.getMessage(),
                properties.getPassThreshold()
            );
        }
    }
}
