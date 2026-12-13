package com.company.smartprocedure.model;

import java.time.Instant;

/** Aperçu d'une conversation pour l'historique : première question de l'agent. */
public record SearchHistory(String id, Instant createdAt, String preview) {
}
