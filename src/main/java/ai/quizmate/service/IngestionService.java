package ai.quizmate.service;

import ai.quizmate.util.TextCleaner;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Service
public class IngestionService {
    private final HybridChunkingService chunkingService;

    public IngestionService(HybridChunkingService chunkingService){
        this.chunkingService = chunkingService;
    }

    public List<String> ingestFile(Path path) throws Exception {
        String text = Files.readString(path);
        text = TextCleaner.cleanText(text);
        return chunkingService.chunkText(text, 512, 50);
    }
}
