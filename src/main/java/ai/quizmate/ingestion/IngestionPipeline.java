package ai.quizmate.ingestion;

import ai.quizmate.config.ChunkingProperties;
import ai.quizmate.service.EmbeddingService;
import ai.quizmate.extractor.MarkdownExtractor;
import ai.quizmate.extractor.PdfExtractor;
import ai.quizmate.service.HybridChunkingService;
import ai.quizmate.util.TextCleaner;
import ai.quizmate.repository.QdrantRepository;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.List;

@Service
public class IngestionPipeline {
    private final HybridChunkingService chunkingService;
    private final EmbeddingService embeddingService;
    private final QdrantRepository qdrantRepository;

    public IngestionPipeline(
            EmbeddingService embeddingService,
            HybridChunkingService chunkingService,
            QdrantRepository qdrantRepository) {
        this.embeddingService = embeddingService;
        this.chunkingService = chunkingService;
        this.qdrantRepository = qdrantRepository;
    }

    public void ingestPdf(String collectionName, Path path, String sourceName) throws Exception {
        String rawText = PdfExtractor.extractText(path);
        processText(collectionName, rawText, sourceName);
    }

    public void ingestMarkdown(String collectionName, Path path, String sourceName) throws Exception {
        String rawText = MarkdownExtractor.extractText(path);
        processText(collectionName, rawText, sourceName);
    }

    private void processText(String collectionName, String rawText, String sourceName) throws Exception {
        int vectorSize = embeddingService.getVectorSize();
        qdrantRepository.createCollectionIfNotExists(collectionName, vectorSize);

        String cleanText = TextCleaner.cleanText(rawText);
        List<String> chunks = chunkingService.chunkText(
                cleanText
        );

        for (String chunk : chunks) {
            float[] embedding = embeddingService.embed(chunk);
            qdrantRepository.insertPoint(collectionName, embedding, chunk, sourceName);
        }
    }
}
