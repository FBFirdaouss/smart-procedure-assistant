package com.company.smartprocedure.service;

import com.company.smartprocedure.service.EmbeddingService;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.googleai.GoogleAiEmbeddingModel;

import java.util.List;

/** Embeddings Gemini via LangChain4j (instancié par AiConfig quand une clé est fournie). */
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
            model = GoogleAiEmbeddingModel.builder().apiKey(apiKey).modelName(modelName).build();
        }
        return model.embed(text).content().vectorAsList().stream().map(Float::doubleValue).toList();
    }
}
