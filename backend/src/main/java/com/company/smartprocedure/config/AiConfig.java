package com.company.smartprocedure.config;

import com.company.smartprocedure.service.EmbeddingService;
import com.company.smartprocedure.service.GenerationService;
import com.company.smartprocedure.service.GeminiEmbeddingService;
import com.company.smartprocedure.service.GeminiService;
import com.company.smartprocedure.service.LocalEmbeddingService;
import com.company.smartprocedure.service.LocalGenerationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Sélection du moteur IA : Gemini si GEMINI_API_KEY est définie,
 * sinon moteur local (hachage lexical + extraction), 100% sans Docker ni clé.
 */
@Configuration
public class AiConfig {

    @Bean
    public EmbeddingService embeddingPort(@Value("${gemini.api-key:}") String apiKey,
                                       @Value("${gemini.embedding-model}") String modelName) {
        return (apiKey != null && !apiKey.isBlank())
                ? new GeminiEmbeddingService(apiKey, modelName)
                : new LocalEmbeddingService();
    }

    @Bean
    public GenerationService llmPort(@Value("${gemini.api-key:}") String apiKey,
                           @Value("${gemini.chat-model}") String modelName) {
        return (apiKey != null && !apiKey.isBlank())
                ? new GeminiService(apiKey, modelName)
                : new LocalGenerationService();
    }
}
