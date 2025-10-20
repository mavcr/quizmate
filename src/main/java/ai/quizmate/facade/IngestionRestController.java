package ai.quizmate.facade;

import ai.quizmate.config.QdrantProperties;
import org.apache.commons.io.FilenameUtils;
import ai.quizmate.ingestion.IngestionPipeline;
import ai.quizmate.model.request.SearchRequest;
import ai.quizmate.service.RetrievalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ingestion")
public class IngestionRestController {

    private final IngestionPipeline ingestionPipeline;
    private final RetrievalService retrievalService;
    private final QdrantProperties qdrantProperties;

    public IngestionRestController(IngestionPipeline ingestionPipeline, RetrievalService retrievalService, QdrantProperties qdrantProperties) {
        this.ingestionPipeline = ingestionPipeline;
        this.retrievalService = retrievalService;
        this.qdrantProperties = qdrantProperties;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("sourceName") String sourceName
    ) {
        try {
            // Create temp file
            String originalFilename = file.getOriginalFilename();
            String extension = FilenameUtils.getExtension(originalFilename);
            
            Path tempFile = Files.createTempFile("upload-", "." + extension);
            file.transferTo(tempFile.toFile());
            
            // Ingest based on file type
            switch (extension.toLowerCase()) {
                case "md" -> ingestionPipeline.ingestMarkdown(
                    qdrantProperties.getCollectionName(),
                    tempFile,
                    sourceName
                );
                case "pdf" -> ingestionPipeline.ingestPdf(
                    qdrantProperties.getCollectionName(),
                    tempFile,
                    sourceName
                );
                default -> {
                    Files.deleteIfExists(tempFile);
                    return ResponseEntity.badRequest()
                        .body(Map.of("error", "Only PDF and Markdown files are supported"));
                }
            }
            
            // Clean up temp file
            Files.deleteIfExists(tempFile);
            
            return ResponseEntity.ok(Map.of(
                "message", "File ingested successfully",
                "sourceName", sourceName,
                "filename", originalFilename
            ));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(Map.of("error", "Failed to ingest file: " + e.getMessage()));
        }
    }

    @PostMapping("/search")
    public List<String> search(@RequestBody SearchRequest request) throws Exception {
        return retrievalService.search(qdrantProperties.getCollectionName(), request.query(), request.source(), request.topK());
    }
}
