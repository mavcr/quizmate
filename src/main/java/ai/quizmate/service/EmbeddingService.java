package ai.quizmate.service;

import ai.djl.ModelException;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.djl.huggingface.translator.TextEmbeddingTranslator;
import ai.djl.inference.Predictor;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ModelZoo;
import ai.djl.translate.TranslateException;
import ai.quizmate.config.EmbeddingProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EmbeddingService {

    private static final Logger logger = LoggerFactory.getLogger(EmbeddingService.class);
    
    private final Predictor<String, float[]> predictor;
    private final int vectorSize;

    public EmbeddingService(EmbeddingProperties properties) throws ModelException, IOException, TranslateException {
        String modelName = properties.getModelName();
        // Load Hugging Face tokenizer
        HuggingFaceTokenizer tokenizer = HuggingFaceTokenizer.newInstance(modelName);

        // Build the translator with the tokenizer
        TextEmbeddingTranslator translator = TextEmbeddingTranslator.builder(tokenizer)
                .build();

        // Load the model
        Criteria<String, float[]> criteria = Criteria.builder()
                .setTypes(String.class, float[].class)
                .optModelUrls("djl://ai.djl.huggingface.pytorch/" + modelName)
                .optTranslator(translator)
                .build();

        predictor = ModelZoo.loadModel(criteria).newPredictor();
        
        // Detect vector size by generating a test embedding
        float[] testEmbedding = predictor.predict("test");
        this.vectorSize = testEmbedding.length;
    }

    public float[] embed(String text) throws TranslateException {
        return predictor.predict(text);
    }
    
    /**
     * Returns the dimensionality of the embedding vectors produced by this model.
     * This is automatically detected when the model is loaded.
     * 
     * @return the vector dimension (e.g., 384 for all-MiniLM-L6-v2)
     */
    public int getVectorSize() {
        return vectorSize;
    }
}
