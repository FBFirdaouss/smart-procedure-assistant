package com.company.assistant.application;

import com.company.assistant.domain.model.AgentPrincipal;
import com.company.assistant.infrastructure.auth.JdbcUserRepository;
import com.company.assistant.infrastructure.auth.JwtService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Authentification des agents (comptes locaux, jeton signé). */
@Service
@Profile("!prod")
public class AuthService {

    private final JdbcUserRepository users;
    private final JwtService jwt;

    public AuthService(JdbcUserRepository users, JwtService jwt) {
        this.users = users;
        this.jwt = jwt;
    }

    public record LoginResult(String token, AgentPrincipal agent) {
    }

    public LoginResult login(String email, String password) {
        var user = users.findByEmail(email == null ? "" : email.trim())
                .orElseThrow(() -> new IllegalArgumentException("Email ou mot de passe incorrect"));
        if (!users.checkPassword(user, password == null ? "" : password)) {
            throw new IllegalArgumentException("Email ou mot de passe incorrect");
        }
        var agent = new AgentPrincipal(user.email(), user.name(), user.department(), user.role());
        return new LoginResult(jwt.issue(agent), agent);
    }

    public void changePassword(String email, String currentPassword, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit contenir au moins 6 caractères.");
        }
        var user = users.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable"));
        if (!users.checkPassword(user, currentPassword == null ? "" : currentPassword)) {
            throw new IllegalArgumentException("Mot de passe actuel incorrect.");
        }
        users.changePassword(user, newPassword);
    }
}
