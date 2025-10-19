package ai.quizmate.service;

import ai.quizmate.config.LlmProperties;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.ChatModel;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

@Service
public class LlmService {

    private final OpenAIClient client;
    private final LlmProperties properties;

    public LlmService(LlmProperties properties) {
        this.client = OpenAIOkHttpClient.fromEnv();
        this.properties = properties;
    }

    /**
     * Generate completion using default model and token limit from configuration.
     */
    public String askLLM(String prompt) throws Exception {
        return askLLM(
                prompt,
                properties.getModelEnum(),
                properties.getMaxCompletionTokens()
        );
    }

    /**
     * Generate completion using explicit model and maxCompletionTokens.
     *
     * @param prompt              The prompt / system+user messages (we supply as "user" message).
     * @param model               ChatModel enum (e.g., ChatModel.GPT_3_5_TURBO or ChatModel.GPT_4_1)
     * @param maxCompletionTokens token budget for the response
     * @return concatenated text output from the LLM
     */
    public String askLLM(String prompt, ChatModel model, long maxCompletionTokens) throws Exception {
        ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                .model(model)
                .maxCompletionTokens(maxCompletionTokens)
                .addUserMessage(prompt)   // simple user message; you can add system/dev messages if needed
                .build();

        ChatCompletion completion = client.chat().completions().create(params);

        // Extract textual content from the response:
        // The SDK represents message content as an Optional<List<ContentPart>>; we flatten & concat.

        return completion.choices().stream()
                .filter(choice -> choice.message().content().isPresent())
                .map(choice -> choice.message().content().get())
                .collect(Collectors.joining("\n"))
                .trim();
    }
}