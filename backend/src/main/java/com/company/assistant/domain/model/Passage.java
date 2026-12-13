package com.company.assistant.domain.model;

import java.util.List;

/** Segment de document indexé, avec ses métadonnées de filtrage et son vecteur. */
public record Passage(
        String id,
        String documentId,
        String documentTitle,
        String department,
        String category,
        String clientType,
        int chunkIndex,
        String text,
        List<Double> embedding
) {
}
