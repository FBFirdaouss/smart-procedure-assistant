package com.company.smartprocedure.model.enums;

/** Cycle de vie d'un document de procédure. Seuls les documents PUBLISHED sont indexés/recherchables. */
public enum DocumentStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED
}
