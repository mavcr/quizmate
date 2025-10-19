package ai.quizmate.facade;

import ai.quizmate.service.AugmentationService;
import ai.quizmate.service.LlmService;
import ai.quizmate.service.RetrievalService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/query")
public class QueryRestController {
    private String collectionName;

    private final RetrievalService retrievalService;
    private final AugmentationService augmentationService;
    private final LlmService llmService;

    public QueryRestController(RetrievalService retrievalService, AugmentationService augmentationService, LlmService llmService) {
        this.retrievalService = retrievalService;
        this.augmentationService = augmentationService;
        this.llmService = llmService;
        this.collectionName = "cs-textbooks";
    }

    @GetMapping
    public String ask(@RequestParam String question) throws Exception {
        // 1. Retrieve context
        List<String> contexts = retrievalService.search(collectionName, question, 5);

        // 2. Build augmented prompt
        String prompt = augmentationService.buildPrompt(5, question, contexts);

        // 3. Call LLM
        return llmService.askLLM(prompt);
    }
}