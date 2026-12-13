package com.company.smartprocedure.dto.response;

/** Procédure enregistrée (« Mes procédures »), enrichie des métadonnées du document. */
public record ProcedureResponse(
        String documentId,
        String title,
        String department,
        String category,
        String clientType,
        String savedAt
) {
}
