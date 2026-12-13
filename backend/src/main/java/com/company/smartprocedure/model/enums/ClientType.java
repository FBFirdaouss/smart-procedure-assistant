package com.company.smartprocedure.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Type de client concerné par une procédure (valeurs stockées/échangées en français). */
public enum ClientType {
    PARTICULIER("Particulier"),
    EMPLOYE("Employé"),
    ENTREPRISE("Entreprise");

    private final String label;

    ClientType(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    public static ClientType fromLabel(String value) {
        if (value == null || value.isBlank()) return null;
        for (ClientType type : values()) {
            if (type.label.equalsIgnoreCase(value.trim()) || type.name().equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Type de client inconnu : " + value
                + " (valeurs acceptées : Particulier, Employé, Entreprise)");
    }

    public static String labelOf(ClientType type) {
        return type == null ? null : type.label;
    }
}
