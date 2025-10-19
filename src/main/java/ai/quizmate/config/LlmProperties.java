package ai.quizmate.config;

import com.openai.models.ChatModel;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for LLM (OpenAI) settings.
 * <p>
 * All properties are REQUIRED and must be explicitly configured in application.properties.
 * The application will fail to start if any required property is missing.
 * <p>
 * Maps to properties with prefix "quizmate.llm" in application.properties.
 */
@Component
@Validated
@ConfigurationProperties(prefix = "quizmate.llm")
public class LlmProperties {

    /**
     * OpenAI model to use (e.g., "gpt-3.5-turbo", "gpt-4")
     * REQUIRED - must be explicitly configured
     */
    @NotEmpty(message = "quizmate.llm.model must be configured")
    private String model;

    /**
     * Maximum completion tokens for LLM responses
     * REQUIRED - must be a positive number
     */
    @Positive(message = "quizmate.llm.max-completion-tokens must be a positive number")
    private long maxCompletionTokens;

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public long getMaxCompletionTokens() {
        return maxCompletionTokens;
    }

    public void setMaxCompletionTokens(long maxCompletionTokens) {
        this.maxCompletionTokens = maxCompletionTokens;
    }

    /**
     * Converts the string model name to ChatModel enum.
     * This is a helper method for the service.
     */
    public ChatModel getModelEnum() {
        return ChatModel.of(model);
    }
}
