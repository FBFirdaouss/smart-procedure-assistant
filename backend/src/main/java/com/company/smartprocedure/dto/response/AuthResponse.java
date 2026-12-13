package com.company.smartprocedure.dto.response;

import com.company.smartprocedure.model.Agent;
import com.company.smartprocedure.security.AgentPrincipal;

/** Réponse de connexion : jeton + informations de l'agent (sans mot de passe). */
public record AuthResponse(String token, AgentInfo agent) {

    public record AgentInfo(String email, String name, String department, String role) {
        public static AgentInfo from(AgentPrincipal principal) {
            return new AgentInfo(principal.email(), principal.name(), principal.department(), principal.role());
        }

        public static AgentInfo from(Agent agent) {
            return new AgentInfo(agent.email(), agent.name(), agent.department(), agent.role());
        }
    }

    public static AuthResponse of(String token, AgentPrincipal principal) {
        return new AuthResponse(token, AgentInfo.from(principal));
    }
}
