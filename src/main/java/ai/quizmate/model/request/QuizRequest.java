package ai.quizmate.model.request;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record QuizRequest(@NotEmpty @NotNull String query, @NotEmpty @NotNull String source, @Min(value = 1) int topVectorResults, @Min(value = 1) int numberOfQuestions) {}
