package ai.quizmate.service;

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
    private final ChatModel defaultModel = ChatModel.GPT_3_5_TURBO;

    public LlmService() {
        this.client = OpenAIOkHttpClient.fromEnv();
    }

    /**
     * Generate completion using default model and token limit.
     */
    public String askLLM(String prompt) throws Exception {
        return askLLM(prompt, defaultModel, 800L);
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