package ai.quizmate.facade;

import org.apache.commons.io.FilenameUtils;
import ai.quizmate.ingestion.IngestionPipeline;
import ai.quizmate.model.request.FileRequest;
import ai.quizmate.model.request.SearchRequest;
import ai.quizmate.service.RetrievalService;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/ingestion")
public class IngestionRestController {

    private final IngestionPipeline ingestionPipeline;
    private final RetrievalService retrievalService;
    private final String collectionName;

    public IngestionRestController(IngestionPipeline ingestionPipeline, RetrievalService retrievalService) {
        this.ingestionPipeline = ingestionPipeline;
        this.retrievalService = retrievalService;
        this.collectionName = "cs-textbooks";
    }

    @PostMapping("/file")
    public void ingestFile(@RequestBody FileRequest request) throws Exception {
        Path path = Path.of(request.path());
        String fileName = path.getFileName().toString();

        switch (FilenameUtils.getExtension(fileName)){
            case "md" -> ingestionPipeline.ingestMarkdown(collectionName, path, fileName);
            case "pdf" -> ingestionPipeline.ingestPdf(collectionName, path, fileName);
            default -> throw new UnsupportedOperationException("Currently we only support Markdown and PDF files for ingestion");
        }
    }

    @PostMapping("/search")
    public List<String> search(@RequestBody SearchRequest request) throws Exception {
        return retrievalService.search(collectionName, request.query(), request.source(), request.topK());
    }
}
