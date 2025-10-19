package ai.quizmate.model.response;

import java.util.List;

public record QuizItem(
        String question,
        String type,
        List<String> options,
        String answer
) {}