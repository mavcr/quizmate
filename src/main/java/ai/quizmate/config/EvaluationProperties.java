package ai.quizmate.config;

import com.openai.models.ChatModel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

/**
 * Configuration properties for RAG evaluation system.
 * 
 * All properties are REQUIRED and must be explicitly configured in application.properties.
 * The application will fail to start if any required property is missing.
 * 
 * Maps to properties with prefix "quizmate.evaluation" in application.properties.
 */
@Component
@Validated
@ConfigurationProperties(prefix = "quizmate.evaluation")
public class EvaluationProperties {

    /**
     * Model to use for LLM-as-a-judge evaluation
     * REQUIRED - typically a more capable model than the one being evaluated
     * Example: "gpt-4" for evaluating "gpt-3.5-turbo" responses
     */
    @NotEmpty(message = "quizmate.evaluation.judge-model must be configured")
    private String judgeModel;

    /**
     * Minimum score threshold (1-5) for a metric to be considered "passing"
     * REQUIRED - must be between 1 and 5
     */
    @Min(value = 1, message = "quizmate.evaluation.pass-threshold must be at least 1")
    @Max(value = 5, message = "quizmate.evaluation.pass-threshold must be at most 5")
    private int passThreshold;

    public String getJudgeModel() {
        return judgeModel;
    }

    public void setJudgeModel(String judgeModel) {
        this.judgeModel = judgeModel;
    }

    public int getPassThreshold() {
        return passThreshold;
    }

    public void setPassThreshold(int passThreshold) {
        this.passThreshold = passThreshold;
    }

    /**
     * Converts the string model name to ChatModel enum for the judge.
     */
    public ChatModel getJudgeModelEnum() {
        return ChatModel.of(judgeModel);
    }
}
