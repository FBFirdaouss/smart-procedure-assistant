package com.company.smartprocedure.dto.response;

/** Passage source d'un document, cité dans la réponse de recherche. */
public record SourceResponse(
        String documentId,
        String title,
        int chunkIndex,
        String excerpt,
        double score
) {
}
