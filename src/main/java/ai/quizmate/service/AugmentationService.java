package ai.quizmate.service;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AugmentationService {

    private static final String BASE_PROMPT = """
            You are an assistant that generates quiz questions and answers based only on the provided context.
            Do not use outside knowledge unless explicitly stated.
            If the context is insufficient to answer a question, say "Not enough information in the context."

            ### Instructions
            1. Read the context carefully.
            2. Generate a quiz with %d questions and answers.
            3. Each question should be clear, unambiguous, and relevant to the context.
            4. Provide answers that are concise, accurate, and grounded only in the context.
            5. Vary the style of questions: multiple-choice, true/false, or open-ended.
            6. Return ONLY valid JSON in the following format:

            {
              "quiz": [
                {
                  "question": "string",
                  "type": "multiple-choice | true-false | open-ended",
                  "options": ["A", "B", "C", "D"], // omit if not multiple-choice
                  "answer": "string"
                }
              ]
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