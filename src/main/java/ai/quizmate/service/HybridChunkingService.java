package ai.quizmate.service;

import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.tokenize.SimpleTokenizer;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class HybridChunkingService {

    private final SentenceDetectorME sentenceDetector;
    private final SimpleTokenizer tokenizer;

    public HybridChunkingService() {
        try (InputStream modelIn = getClass().getResourceAsStream("/models/en-sent.bin")) {
            SentenceModel model = new SentenceModel(modelIn);
            this.sentenceDetector = new SentenceDetectorME(model);
            this.tokenizer = SimpleTokenizer.INSTANCE;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load OpenNLP model", e);
        }
    }

    /**
     * Split text into sentence-aware, token-limited chunks with overlap.
     *
     * @param text          The raw text to chunk
     * @param maxTokens     Maximum tokens per chunk
     * @param overlapTokens Overlap between chunks
     * @return List of coherent chunks
     */
    public List<String> chunkText(String text, int maxTokens, int overlapTokens) {
        String[] sentences = sentenceDetector.sentDetect(text);

        List<String> chunks = new ArrayList<>();
        List<String> currentSentences = new ArrayList<>();
        int currentTokenCount = 0;

        for (String sentence : sentences) {
            int sentenceTokens = tokenizer.tokenize(sentence).length;

            // If adding this sentence exceeds the limit → finalize current chunk
            if (currentTokenCount + sentenceTokens > maxTokens) {
                if (!currentSentences.isEmpty()) {
                    String chunk = String.join(" ", currentSentences);
                    chunks.add(chunk);

                    // Handle overlap: keep last X tokens as seed for next chunk
                    currentSentences = keepOverlap(chunk, overlapTokens);
                    currentTokenCount = tokenizer.tokenize(String.join(" ", currentSentences)).length;
                }
            }

            currentSentences.add(sentence);
            currentTokenCount += sentenceTokens;
        }

        // Add the last chunk
        if (!currentSentences.isEmpty()) {
            chunks.add(String.join(" ", currentSentences));
        }

        return chunks;
    }

    /**
     * Helper: retain last N tokens for overlap.
     */
    private List<String> keepOverlap(String chunk, int overlapTokens) {
        String[] tokens = tokenizer.tokenize(chunk);

        int start = Math.max(0, tokens.length - overlapTokens);
        StringBuilder overlapText = new StringBuilder();
        for (int i = start; i < tokens.length; i++) {
            overlapText.append(tokens[i]).append(" ");
        }

        // Return overlap as one "sentence" (simplified)
        List<String> overlap = new ArrayList<>();
        overlap.add(overlapText.toString().trim());
        return overlap;
    }
}

