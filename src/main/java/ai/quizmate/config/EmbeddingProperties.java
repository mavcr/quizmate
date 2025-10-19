package ai.quizmate.config;

import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for text embedding models.
 * <p>
 * All properties are REQUIRED and must be explicitly configured in application.properties.
 * The application will fail to start if any required property is missing.
 * <p>
 * Maps to properties with prefix "quizmate.embedding" in application.properties.
 */
@Component
@Validated
@ConfigurationProperties(prefix = "quizmate.embedding")
public class EmbeddingProperties {

    /**
     * Hugging Face model identifier for embeddings
     * REQUIRED - must be explicitly configured
     * Example: "sentence-transformers/all-MiniLM-L6-v2"
     */
    @NotEmpty(message = "quizmate.embedding.model-name must be configured")
    private String modelName;

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }
}
