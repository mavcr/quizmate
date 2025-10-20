package ai.quizmate.config;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for Qdrant vector database.
 * <p>
 * All properties are REQUIRED and must be explicitly configured in application.properties.
 * The application will fail to start if any required property is missing.
 * <p>
 * Maps to properties with prefix "quizmate.qdrant" in application.properties.
 */
@Component
@Validated
@ConfigurationProperties(prefix = "quizmate.qdrant")
public class QdrantProperties {

    /**
     * Qdrant server host (e.g., "localhost", "qdrant.example.com")
     * REQUIRED - must be explicitly configured
     */
    @NotEmpty(message = "quizmate.qdrant.host must be configured")
    private String host;

    /**
     * Qdrant server port
     * REQUIRED - must be a positive integer
     */
    @Positive(message = "quizmate.qdrant.port must be a positive number")
    private int port;

    /**
     * Whether to use SSL/TLS for the connection
     * REQUIRED - must be explicitly set to true or false
     */
    private boolean useSsl;

    /**
     * Default collection name to use for vector storage
     * REQUIRED - must be explicitly configured
     */
    @NotEmpty(message = "quizmate.qdrant.collection-name must be configured")
    private String collectionName;

    // Getters and Setters

    public String getHost() {
        return host;
    }

    public void setHost(String host) {
        this.host = host;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public boolean isUseSsl() {
        return useSsl;
    }

    public void setUseSsl(boolean useSsl) {
        this.useSsl = useSsl;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public void setCollectionName(String collectionName) {
        this.collectionName = collectionName;
    }
}
