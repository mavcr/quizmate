package ai.quizmate.repository;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.WithPayloadSelectorFactory;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Points;
import org.springframework.stereotype.Repository;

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

    public QdrantRepository(){
        this.client = new QdrantClient(QdrantGrpcClient.newBuilder("localhost", 6334, false)
                .build());
    }

    public void createCollectionIfNotExists(String collectionName) throws Exception {
        boolean exists = Boolean.TRUE.equals(client.collectionExistsAsync(collectionName).get());
        if (!exists) {
            client.createCollectionAsync(collectionName,
                    Collections.VectorParams.newBuilder()
                            .setDistance(Collections.Distance.Cosine)
                            .setSize(384)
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

    public List<Points.ScoredPoint> search(String collectionName, float[] queryEmbedding, int topK) throws ExecutionException, InterruptedException {
        List<Float> vector = new java.util.ArrayList<>(queryEmbedding.length);
        for (float f : queryEmbedding) {
            vector.add(f);
        }

        return client.searchAsync(
                Points.SearchPoints.newBuilder()
                        .setCollectionName(collectionName)
                        .addAllVector(vector)
                        .setLimit(topK)
                        .setWithPayload(WithPayloadSelectorFactory.enable(true))
                        .build()
        ).get();
    }
}
