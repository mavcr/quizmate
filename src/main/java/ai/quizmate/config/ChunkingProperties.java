package ai.quizmate.config;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for text chunking.
 * <p>
 * All properties are REQUIRED and must be explicitly configured in application.properties.
 * The application will fail to start if any required property is missing.
 * <p>
 * Maps to properties with prefix "quizmate.chunking" in application.properties.
 */
@Component
@Validated
@ConfigurationProperties(prefix = "quizmate.chunking")
public class ChunkingProperties {

    /**
     * Maximum number of tokens per chunk
     * REQUIRED - must be a positive integer
     */
    @Positive(message = "quizmate.chunking.max-tokens must be a positive number")
    private int maxTokens;

    /**
     * Number of overlapping tokens between consecutive chunks
     * REQUIRED - must be a positive integer
     */
    @Positive(message = "quizmate.chunking.overlap-tokens must be a positive number")
    private int overlapTokens;

    public int getMaxTokens() {
        return maxTokens;
    }

    public void setMaxTokens(int maxTokens) {
        this.maxTokens = maxTokens;
    }

    public int getOverlapTokens() {
        return overlapTokens;
    }

    public void setOverlapTokens(int overlapTokens) {
        this.overlapTokens = overlapTokens;
    }
}
