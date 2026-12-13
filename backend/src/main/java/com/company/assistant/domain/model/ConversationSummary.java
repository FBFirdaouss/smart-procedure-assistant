package com.company.assistant.domain.model;

import java.time.Instant;

/** Aperçu d'une conversation pour l'historique : première question de l'agent. */
public record ConversationSummary(String id, Instant createdAt, String preview) {
}
