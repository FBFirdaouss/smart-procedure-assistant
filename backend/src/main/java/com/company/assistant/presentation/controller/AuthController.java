package com.company.assistant.presentation.controller;

import com.company.assistant.application.AuthService;
import com.company.assistant.domain.model.AgentPrincipal;
import com.company.assistant.presentation.security.AuthFilter;
import jakarta.validation.constraints.NotBlank;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Profile("!prod")
public class AuthController {

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {
    }

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest request) {
        var result = auth.login(request.email(), request.password());
        return Map.of("token", result.token(), "agent", agentMap(result.agent()));
    }

    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank String newPassword) {
    }

    @PostMapping("/change-password")
    public Map<String, String> changePassword(@RequestBody ChangePasswordRequest request,
                                              @RequestAttribute(AuthFilter.AGENT_ATTRIBUTE) AgentPrincipal agent) {
        if (agent == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        auth.changePassword(agent.email(), request.currentPassword(), request.newPassword());
        return Map.of("status", "changed");
    }

    @GetMapping("/me")
    public Map<String, Object> me(@RequestAttribute(AuthFilter.AGENT_ATTRIBUTE) AgentPrincipal agent) {
        if (agent == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        return agentMap(agent);
    }

    static Map<String, Object> agentMap(AgentPrincipal a) {
        return Map.of("email", a.email(), "name", a.name(), "department", a.department(), "role", a.role());
    }
}
