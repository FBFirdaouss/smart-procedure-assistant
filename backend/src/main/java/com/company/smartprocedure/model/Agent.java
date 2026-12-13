package com.company.smartprocedure.model;

/** Compte agent (utilisateur de l'application), persistant en base locale. */
public record Agent(
        String email,
        String name,
        String department,
        String role,
        String salt,
        String passwordHash
) {
}
