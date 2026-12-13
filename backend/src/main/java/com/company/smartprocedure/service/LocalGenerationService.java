package com.company.smartprocedure.service;

import com.company.smartprocedure.service.GenerationService;

import java.util.ArrayList;
import java.util.List;

/**
 * Profil demo : construit la réponse par extraction des passages,
 * sans appeler de LLM externe. Comportement déterministe et testable.
 */
public class LocalGenerationService implements GenerationService {

    @Override
    public String generate(String systemPrompt, String userPrompt) {
        String body = userPrompt;
        int idx = body.indexOf("Passages documentaires :");
        if (idx >= 0) body = body.substring(idx + "Passages documentaires :".length());

        List<String> sentences = new ArrayList<>();
        for (String part : body.replaceAll("(?m)^--- Source.*$", "").split("(?<=[.!?])\\s+")) {
            String s = part.replaceAll("\\s+", " ").trim();
            if (s.length() > 25) sentences.add(s);
            if (sentences.size() == 5) break;
        }

        StringBuilder sb = new StringBuilder("Procédure recommandée d'après les documents internes :\n");
        for (int i = 0; i < sentences.size(); i++) {
            sb.append(i + 1).append(". ").append(sentences.get(i)).append("\n");
        }
        sb.append("\nVérifiez les conditions dans les sources ci-dessous avant d'appliquer la procédure.");
        return sb.toString().trim();
    }
}
