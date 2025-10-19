package ai.quizmate.model.enums;

public enum ErrorCode {
    NONE,                  // No error
    NOT_ENOUGH_CONTEXT,    // Not enough context to provide a good answer from LLM
    CONTEXT_NOT_FOUND,     // No data retrieved from Qdrant
    LLM_RESPONSE_EMPTY,    // Model returned no output
    SOURCE_NOT_FOUND,      // Source is not found in Qdrant
    UNKNOWN                // Catch-all for unexpected errors
}