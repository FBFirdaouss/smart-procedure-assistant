package com.company.assistant.domain.port;

/** Génération de texte (Gemini en prod, moteur factice en démo). */
public interface LlmPort {
    String generate(String systemPrompt, String userPrompt);
}
