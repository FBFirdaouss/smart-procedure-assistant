package com.company.assistant.domain.model;

import java.time.Instant;

/** Procédure enregistrée par un agent dans « Mes procédures ». */
public record SavedProcedure(String documentId, String title, Instant savedAt) {
}
