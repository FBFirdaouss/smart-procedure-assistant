package com.company.assistant.infrastructure.ai;

import com.company.assistant.domain.port.EmbeddingPort;
import com.company.assistant.domain.port.LlmPort;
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
    public EmbeddingPort embeddingPort(@Value("${gemini.api-key:}") String apiKey,
                                       @Value("${gemini.embedding-model}") String modelName) {
        return (apiKey != null && !apiKey.isBlank())
                ? new GeminiEmbeddingService(apiKey, modelName)
                : new FakeEmbeddingService();
    }

    @Bean
    public LlmPort llmPort(@Value("${gemini.api-key:}") String apiKey,
                           @Value("${gemini.chat-model}") String modelName) {
        return (apiKey != null && !apiKey.isBlank())
                ? new GeminiLlmService(apiKey, modelName)
                : new FakeLlmService();
    }
}
