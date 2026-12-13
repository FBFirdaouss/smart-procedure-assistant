package com.company.smartprocedure.dto.response;

import java.util.List;

/** Réponse de recherche IA : procédure proposée ou demande de précision. */
public record SearchResponse(
        String answer,
        List<String> steps,
        List<SourceResponse> sources,
        String clarificationQuestion,
        double confidence,
        String conversationId
) {
}
