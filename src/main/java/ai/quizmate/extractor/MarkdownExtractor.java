package ai.quizmate.extractor;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MarkdownExtractor {
    public static String extractText(Path file) throws IOException {
        String content = Files.readString(file);
        // Strip markdown symbols but keep structure
        return content.replaceAll("#+", "")
                .replaceAll("`", "")
                .replaceAll("\\*", "");
    }
}
