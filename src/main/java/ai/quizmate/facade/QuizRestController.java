package ai.quizmate.facade;

import ai.quizmate.config.QdrantProperties;
import ai.quizmate.model.enums.ErrorCode;
import ai.quizmate.model.request.QuizRequest;
import ai.quizmate.model.response.LLMResponse;
import ai.quizmate.service.AugmentationService;
import ai.quizmate.service.LlmService;
import ai.quizmate.service.RetrievalService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quiz")
public class QuizRestController {

    private final RetrievalService retrievalService;
    private final AugmentationService augmentationService;
    private final LlmService llmService;
    private final QdrantProperties qdrantProperties;

    private final ObjectMapper mapper = new ObjectMapper();

    public QuizRestController(
        RetrievalService retrievalService,
        AugmentationService augmentationService,
        LlmService llmService,
        QdrantProperties qdrantProperties
    ) {
        this.retrievalService = retrievalService;
        this.augmentationService = augmentationService;
        this.llmService = llmService;
        this.qdrantProperties = qdrantProperties;
    }

    @PostMapping
    public LLMResponse ask(@RequestBody @Valid QuizRequest quizRequest) {
        try {

            // 1. Retrieve context
            List<String> context = retrievalService.search(
                qdrantProperties.getCollectionName(),
                quizRequest.query(),
                quizRequest.source(),
                quizRequest.topVectorResults()
            );

            // 2. Build augmented prompt
            String prompt = augmentationService.buildPrompt(quizRequest.numberOfQuestions(), quizRequest.query(), context);

            // 3. Call LLM
            String rawResponse = llmService.askLLM(prompt);

            // 4. Parse response
            LLMResponse parsed = mapper.readValue(rawResponse, LLMResponse.class);

            if (!parsed.errorCode().equals(ErrorCode.NONE)) {
                return LLMResponse.failure(parsed.error(), parsed.errorCode());
            }

            return LLMResponse.success(parsed.quiz());
        } catch (Exception e) {
            return LLMResponse.failure("Error processing LLM response: " + e.getMessage(), ErrorCode.UNKNOWN);
        }
    }
}