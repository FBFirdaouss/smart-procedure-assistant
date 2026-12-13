package com.company.smartprocedure.dto.request;

import jakarta.validation.constraints.NotBlank;

public record SearchRequest(
        @NotBlank(message = "La description de la situation est obligatoire")
        String situation,
        String department,
        String category,
        String clientType,
        /** Texte brut de l'utilisateur si différent de situation (réponse à une précision). */
        String userText,
        /** Conversation en cours (null = nouvelle conversation). */
        String conversationId
) {
}
