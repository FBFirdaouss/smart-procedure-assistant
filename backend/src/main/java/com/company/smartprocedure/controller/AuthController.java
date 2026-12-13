package com.company.smartprocedure.controller;

import com.company.smartprocedure.dto.request.LoginRequest;
import com.company.smartprocedure.dto.response.AuthResponse;
import com.company.smartprocedure.security.AgentPrincipal;
import com.company.smartprocedure.security.JwtAuthenticationFilter;
import com.company.smartprocedure.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Profile("!prod")
public class AuthController {

    public record ChangePasswordRequest(String currentPassword, String newPassword) {
    }

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return auth.login(request.email(), request.password());
    }

    @PostMapping("/change-password")
    public Map<String, String> changePassword(@RequestBody ChangePasswordRequest request,
                                              @RequestAttribute(JwtAuthenticationFilter.AGENT_ATTRIBUTE)
                                              AgentPrincipal agent) {
        if (agent == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        auth.changePassword(agent.email(), request.currentPassword(), request.newPassword());
        return Map.of("status", "changed");
    }

    @GetMapping("/me")
    public AuthResponse.AgentInfo me(@RequestAttribute(JwtAuthenticationFilter.AGENT_ATTRIBUTE)
                                     AgentPrincipal agent) {
        if (agent == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        return AuthResponse.AgentInfo.from(agent);
    }
}
