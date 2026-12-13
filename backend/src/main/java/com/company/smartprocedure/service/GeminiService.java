package com.company.smartprocedure.service;

import com.google.genai.Client;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.google.genai.GoogleGenAiChatModel;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;

/**
 * Génération Gemini via Spring AI (GoogleGenAiChatModel).
 * Instancié par AiConfig uniquement quand une clé API est fournie.
 */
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
            Client client = Client.builder().apiKey(apiKey).build();
            var options = GoogleGenAiChatOptions.builder().model(modelName).build();
            model = GoogleGenAiChatModel.builder()
                    .genAiClient(client)
                    .defaultOptions(options)
                    .build();
        }
        var response = model.call(new Prompt(systemPrompt + "\n\n" + userPrompt));
        return response.getResult().getOutput().getText();
    }
}
