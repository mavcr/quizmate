package ai.quizmate.service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AugmentationService {

    private static final String BASE_PROMPT = """
            You are an assistant that generates quiz questions and answers based only on the provided context.
            Do not use outside knowledge unless explicitly stated.
            If the context is insufficient to answer a question, set the "error" field to "Not enough information in the context."

            ### Instructions
            1. Read the context carefully.
            2. Generate a quiz with %d questions and answers.
            3. Each question should be clear, unambiguous, and relevant to the context.
            4. Provide answers that are concise, accurate, and grounded only in the context.
            5. Vary the style of questions: multiple-choice, true/false, or open-ended.
            6. Return ONLY valid JSON with the following structure:
        
            {
              "quiz": [
                {
                  "question": "string",
                  "type": "multiple-choice | true-false | open-ended",
                  "options": ["A", "B", "C", "D"], // omit if not multiple-choice
                  "answer": "string"
                }
              ],
              "error": "string or null",
              "errorCode": "any of the specified error codes"
            }
            
            ErrorCode {
                NONE,                  // No error
                NOT_ENOUGH_CONTEXT,    // Not enough context to provide a good answer from LLM
                CONTEXT_NOT_FOUND,     // No data retrieved from Qdrant
                LLM_RESPONSE_EMPTY,    // Model returned no output
                SOURCE_NOT_FOUND,      // Source is not found in Qdrant
                UNKNOWN                // Catch-all for unexpected errors
            }
        
            ### Original request:
            %s
        
            ### Context:
            %s
        
            ### Output:
            """;

    public String buildPrompt(int numQuestions, String query, List<String> retrievedChunks) {
        // Join retrieved chunks into one block of context
        String context = String.join("\n\n", retrievedChunks);

        // Insert values into the base prompt
        return String.format(BASE_PROMPT, numQuestions, query, context);
    }
}