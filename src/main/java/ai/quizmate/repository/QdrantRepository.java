package ai.quizmate.repository;

import ai.quizmate.config.QdrantProperties;
import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.WithPayloadSelectorFactory;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Points;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static io.qdrant.client.PointIdFactory.id;
import static io.qdrant.client.ValueFactory.value;
import static io.qdrant.client.VectorsFactory.vectors;

@Repository
public class QdrantRepository {
    private final QdrantClient client;

    public QdrantRepository(QdrantProperties properties){
        this.client = new QdrantClient(QdrantGrpcClient.newBuilder(
                properties.getHost(),
                properties.getPort(),
                properties.isUseSsl())
                .build());
    }

    public void createCollectionIfNotExists(String collectionName, int vectorSize) throws Exception {
        boolean exists = Boolean.TRUE.equals(client.collectionExistsAsync(collectionName).get());
        if (!exists) {
            client.createCollectionAsync(collectionName,
                    Collections.VectorParams.newBuilder()
                            .setDistance(Collections.Distance.Cosine)
                            .setSize(vectorSize)
                            .build()
            ).get();
        }
    }

    public void insertPoint(String collectionName, float[] embedding, String text, String source) throws Exception {
        Points.PointStruct point = Points.PointStruct.newBuilder()
                .setId(id(UUID.randomUUID()))
                .setVectors(vectors(embedding))
                .putAllPayload(Map.of(
                        "text", value(text),
                        "source", value(source)
                ))
                .build();

        client.upsertAsync(collectionName, List.of(point)).get();
    }

    public List<Points.ScoredPoint> search(
            String collectionName,
            String sourceFilter,
            float[] queryEmbedding,
            int topK
    ) throws ExecutionException, InterruptedException {

        // Convert float[] to List<Float>
        List<Float> vector = new ArrayList<>(queryEmbedding.length);
        for (float f : queryEmbedding) {
            vector.add(f);
        }

        Points.SearchPoints.Builder searchBuilder = Points.SearchPoints.newBuilder()
                .setCollectionName(collectionName)
                .addAllVector(vector)
                .setLimit(topK)
                .setWithPayload(WithPayloadSelectorFactory.enable(true));

        // Apply filter only if a source is specified
        if (sourceFilter != null && !sourceFilter.isEmpty()) {
            Points.Filter filter = Points.Filter.newBuilder()
                    .addMust(Points.Condition.newBuilder()
                            .setField(Points.FieldCondition.newBuilder()
                                    .setKey("source")
                                    .setMatch(Points.Match.newBuilder()
                                            .setKeyword(sourceFilter)
                                            .build())
                                    .build())
                            .build())
                    .build();

            searchBuilder.setFilter(filter);
        }

        return client.searchAsync(searchBuilder.build()).get();
    }

    public boolean sourceExists(String collectionName, String source) {
        try {
            if (source == null || source.isEmpty()) {
                return false;
            }

            // Build a filter for payload field "source" == source
            Points.Filter filter = Points.Filter.newBuilder()
                    .addMust(Points.Condition.newBuilder()
                            .setField(Points.FieldCondition.newBuilder()
                                    .setKey("source")
                                    .setMatch(Points.Match.newBuilder()
                                            .setKeyword(source)
                                            .build())
                                    .build())
                            .build())
                    .build();

            // Build scroll request to check existence
            Points.ScrollPoints scrollRequest = Points.ScrollPoints.newBuilder()
                    .setCollectionName(collectionName)
                    .setFilter(filter)
                    .setLimit(1) // only check for one
                    .setWithPayload(WithPayloadSelectorFactory.enable(false))
                    .build();

            // Execute scroll
            Points.ScrollResponse response = client.scrollAsync(scrollRequest).get();

            return response != null
                    && response.getResultCount() > 0
                    && response.getResult(0) != null;

        } catch (Exception e) {
            return false;
        }
    }

}
