package com.company.smartprocedure.service;

import com.company.smartprocedure.dto.response.AuthResponse;
import com.company.smartprocedure.exception.BusinessException;
import com.company.smartprocedure.repository.AgentRepository;
import com.company.smartprocedure.security.AgentPrincipal;
import com.company.smartprocedure.security.JwtService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Authentification des agents (comptes locaux, jeton signé). */
@Service
@Profile("!prod")
public class AuthService {

    private final AgentRepository agents;
    private final JwtService jwt;

    public AuthService(AgentRepository agents, JwtService jwt) {
        this.agents = agents;
        this.jwt = jwt;
    }

    public AuthResponse login(String email, String password) {
        var agent = agents.findByEmail(email == null ? "" : email.trim())
                .orElseThrow(() -> new BusinessException("Email ou mot de passe incorrect"));
        if (!agents.checkPassword(agent, password == null ? "" : password)) {
            throw new BusinessException("Email ou mot de passe incorrect");
        }
        var principal = new AgentPrincipal(agent.email(), agent.name(), agent.department(), agent.role());
        return AuthResponse.of(jwt.issue(principal), principal);
    }

    public void changePassword(String email, String currentPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new BusinessException("Le nouveau mot de passe doit contenir au moins 6 caractères.");
        }
        var agent = agents.findByEmail(email)
                .orElseThrow(() -> new BusinessException("Compte introuvable"));
        if (!agents.checkPassword(agent, currentPassword == null ? "" : currentPassword)) {
            throw new BusinessException("Mot de passe actuel incorrect.");
        }
        agents.changePassword(agent, newPassword);
    }
}
