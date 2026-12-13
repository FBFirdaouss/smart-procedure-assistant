package com.company.smartprocedure.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.google.genai.GoogleGenAiEmbeddingConnectionDetails;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingModel;
import org.springframework.ai.google.genai.text.GoogleGenAiTextEmbeddingOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Embeddings Gemini via Spring AI (GoogleGenAiTextEmbeddingModel).
 * Instancié par AiConfig uniquement quand une clé API est fournie.
 */
public class GeminiEmbeddingService implements EmbeddingService {

    private final String apiKey;
    private final String modelName;
    private EmbeddingModel model;

    public GeminiEmbeddingService(String apiKey, String modelName) {
        this.apiKey = apiKey;
        this.modelName = modelName;
    }

    @Override
    public synchronized List<Double> embed(String text) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY manquante : définissez la variable d'environnement.");
        }
        if (model == null) {
            var connectionDetails = GoogleGenAiEmbeddingConnectionDetails.builder()
                    .apiKey(apiKey)
                    .build();
            var options = GoogleGenAiTextEmbeddingOptions.builder()
                    .model(modelName)
                    .build();
            model = new GoogleGenAiTextEmbeddingModel(connectionDetails, options);
        }
        float[] vector = model.embed(text);
        List<Double> out = new ArrayList<>(vector.length);
        for (float value : vector) {
            out.add((double) value);
        }
        return out;
    }
}
