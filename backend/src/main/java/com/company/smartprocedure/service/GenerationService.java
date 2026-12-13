package com.company.smartprocedure.service;

/** Génération de texte (Gemini en prod, moteur factice en démo). */
public interface GenerationService {
    String generate(String systemPrompt, String userPrompt);
}
