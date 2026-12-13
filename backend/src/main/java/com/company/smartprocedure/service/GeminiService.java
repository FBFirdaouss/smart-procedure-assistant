package com.company.smartprocedure.service;

import com.company.smartprocedure.service.GenerationService;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;

/** Génération Gemini via LangChain4j (instancié par AiConfig quand une clé est fournie). */
public class GeminiService implements GenerationService {

    private final String apiKey;
    private final String modelName;
    private ChatModel model;

    public GeminiService(String apiKey, String modelName) {
        this.apiKey = apiKey;
        this.modelName = modelName;
    }

    @Override
    public synchronized String generate(String systemPrompt, String userPrompt) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("GEMINI_API_KEY manquante : définissez la variable d'environnement.");
        }
        if (model == null) {
            model = GoogleAiGeminiChatModel.builder().apiKey(apiKey).modelName(modelName).build();
        }
        return model.chat(systemPrompt + "\n\n" + userPrompt);
    }
}
