package ai.quizmate.facade;

import ai.quizmate.config.QdrantProperties;
import ai.quizmate.service.SourceService;
import org.apache.commons.io.FilenameUtils;
import ai.quizmate.ingestion.IngestionPipeline;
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
    private final QdrantProperties qdrantProperties;
    private final SourceService sourceService;

    public IngestionRestController(
        IngestionPipeline ingestionPipeline,
        QdrantProperties qdrantProperties,
        SourceService sourceService
    ) {
        this.ingestionPipeline = ingestionPipeline;
        this.qdrantProperties = qdrantProperties;
        this.sourceService = sourceService;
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
                case "md" -> {
                    ingestionPipeline.ingestMarkdown(
                        qdrantProperties.getCollectionName(),
                        tempFile,
                        sourceName
                    );

                    sourceService.registerSource(sourceName, originalFilename, "md");
                }
                case "pdf" -> {
                    ingestionPipeline.ingestPdf(
                        qdrantProperties.getCollectionName(),
                        tempFile,
                        sourceName
                    );

                    sourceService.registerSource(sourceName, originalFilename, "pdf");
                }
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

    @GetMapping("/sources")
    public ResponseEntity<List<String>> getSources() {
        try {
            List<String> sources = sourceService.getAllSourceNames();
            return ResponseEntity.ok(sources);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(List.of());
        }
    }
}
