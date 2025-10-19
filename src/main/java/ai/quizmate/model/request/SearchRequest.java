package ai.quizmate.model.request;

public record SearchRequest(String query, String source, int topK) {}
