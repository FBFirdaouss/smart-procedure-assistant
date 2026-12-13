package com.company.assistant.presentation.dto;

import com.company.assistant.domain.model.Document;

import java.time.Instant;

public record DocumentResponse(
        String id,
        String title,
        String department,
        String category,
        String clientType,
        String fileName,
        Instant createdAt,
        /** Aperçu du texte (évite de renvoyer tout le document en liste). */
        String excerpt
) {
    public static DocumentResponse from(Document d) {
        String t = d.getText() == null ? "" : d.getText().replaceAll("\\s+", " ").trim();
        return new DocumentResponse(d.getId(), d.getTitle(), d.getDepartment(), d.getCategory(),
                d.getClientType(), d.getFileName(), d.getCreatedAt(),
                t.length() > 200 ? t.substring(0, 200) + "…" : t);
    }
}
