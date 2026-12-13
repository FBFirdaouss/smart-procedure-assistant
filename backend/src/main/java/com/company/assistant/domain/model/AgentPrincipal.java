package com.company.assistant.domain.model;

/** Agent connecté (extrait du jeton). ADMIN = tous les départements. */
public record AgentPrincipal(String email, String name, String department, String role) {

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
