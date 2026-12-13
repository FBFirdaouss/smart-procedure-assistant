package com.company.assistant.domain.model;

import java.util.List;

/** Résultat d'une recherche. Si clarification != null, aucune procédure n'est conclue. */
public record SearchResult(
        String answer,
        List<String> steps,
        List<Source> sources,
        String clarificationQuestion,
        double confidence,
        String conversationId
) {
    public record Source(String documentId, String title, int chunkIndex, String excerpt, double score) {
    }

    public static SearchResult clarification(String question, double confidence, String conversationId) {
        return new SearchResult(null, List.of(), List.of(), question, confidence, conversationId);
    }

    public SearchResult withConversation(String id) {
        return new SearchResult(answer, steps, sources, clarificationQuestion, confidence, id);
    }
}
