package ai.quizmate.model.response;

import ai.quizmate.model.enums.ErrorCode;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LLMResponse(
        boolean success,
        List<QuizItem> quiz,
        String error,
        ErrorCode errorCode
) {
    public static LLMResponse success(List<QuizItem> quiz) {
        return new LLMResponse(true, quiz, null, ErrorCode.NONE);
    }

    public static LLMResponse failure(String errorMessage, ErrorCode errorCode) {
        return new LLMResponse(false, null, errorMessage, errorCode);
    }
}