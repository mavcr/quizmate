package ai.quizmate.util;


public class TextCleaner {
    public static String cleanText(String raw) {
        return raw.replaceAll("\\s+", " ")
                .replaceAll("[^\\x00-\\x7F]", "");
    }
}
