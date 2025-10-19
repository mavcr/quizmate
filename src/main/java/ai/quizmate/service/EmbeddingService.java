package ai.quizmate.service;

import ai.djl.ModelException;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import ai.djl.huggingface.translator.TextEmbeddingTranslator;
import ai.djl.inference.Predictor;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ModelZoo;
import ai.djl.translate.TranslateException;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class EmbeddingService {

    private final Predictor<String, float[]> predictor;

    public EmbeddingService() throws ModelException, IOException {
        // Load Hugging Face tokenizer
        HuggingFaceTokenizer tokenizer = HuggingFaceTokenizer.newInstance("sentence-transformers/all-MiniLM-L6-v2");

        // Build the translator with the tokenizer
        TextEmbeddingTranslator translator = TextEmbeddingTranslator.builder(tokenizer)
                .build();

        // Load the model
        Criteria<String, float[]> criteria = Criteria.builder()
                .setTypes(String.class, float[].class)
                .optModelUrls("djl://ai.djl.huggingface.pytorch/sentence-transformers/all-MiniLM-L6-v2")
                .optTranslator(translator)
                .build();

        predictor = ModelZoo.loadModel(criteria).newPredictor();
    }

    public float[] embed(String text) throws TranslateException {
        return predictor.predict(text);
    }
}