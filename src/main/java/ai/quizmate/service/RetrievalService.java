package ai.quizmate.service;

import io.qdrant.client.grpc.Points;
import ai.quizmate.repository.QdrantRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RetrievalService {

    private final QdrantRepository qdrantRepository;
    private final EmbeddingService embeddingService; // your DJL embeddings

    public RetrievalService(QdrantRepository qdrantRepository, EmbeddingService embeddingService) {
        this.qdrantRepository = qdrantRepository;
        this.embeddingService = embeddingService;
    }

    public List<String> search(String collectionName, String query, String sourceFilter, int topK) throws Exception {
        if (!qdrantRepository.sourceExists(collectionName, sourceFilter)){
            throw new RuntimeException("Source doesn't exist in Qdrant. Check if there's a typo on the source name or if it the source need to be ingested first.");
        }

        // 1. Embed the query
        float[] queryEmbedding = embeddingService.embed(query);

        // 2. Perform vector search in Qdrant
        List<Points.ScoredPoint> searchResult = qdrantRepository.search(collectionName, sourceFilter, queryEmbedding, topK);

        // 3. Extract the payload (original chunk text)
        return searchResult.stream()
                .map(point -> point.getPayloadMap().get("text").getStringValue())
                .collect(Collectors.toList());
    }
}