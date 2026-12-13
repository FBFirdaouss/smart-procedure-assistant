package com.company.assistant.presentation.security;

import com.company.assistant.domain.model.AgentPrincipal;
import com.company.assistant.infrastructure.auth.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;

/**
 * Protège /api/** : exige un Bearer token valide (sauf login/health).
 * L'agent authentifié est exposé en attribut de requête "agent".
 */
@Component
@Profile("!prod")
public class AuthFilter extends OncePerRequestFilter {

    private static final Set<String> PUBLIC = Set.of("/api/auth/login", "/api/health");
    public static final String AGENT_ATTRIBUTE = "agent";

    private final JwtService jwt;

    public AuthFilter(JwtService jwt) {
        this.jwt = jwt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI();
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || PUBLIC.contains(path)
                || !path.startsWith("/api/")) {
            chain.doFilter(request, response);
            return;
        }
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            sendError(response, 401, "Authentification requise : connectez-vous.");
            return;
        }
        try {
            AgentPrincipal agent = jwt.parse(header.substring(7).trim());
            request.setAttribute(AGENT_ATTRIBUTE, agent);
            chain.doFilter(request, response);
        } catch (Exception e) {
            sendError(response, 401, "Session invalide ou expirée : " + e.getMessage());
        }
    }

    private void sendError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\":\"" + message.replace("\"", "'") + "\"}");
    }
}
