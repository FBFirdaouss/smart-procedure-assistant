package com.company.smartprocedure.controller;

import com.company.smartprocedure.dto.request.SearchRequest;
import com.company.smartprocedure.dto.response.SearchResponse;
import com.company.smartprocedure.security.AgentPrincipal;
import com.company.smartprocedure.security.JwtAuthenticationFilter;
import com.company.smartprocedure.service.SearchService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    @PostMapping("/search")
    public SearchResponse search(@Valid @RequestBody SearchRequest request,
                                 @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
                                 AgentPrincipal agent) {
        // Droits d'accès issus de la session (jamais du client) : admin = tout,
        // agent = uniquement son département.
        Set<String> allowed = null;
        if (agent != null && !agent.isAdmin()) {
            allowed = new HashSet<>(Set.of(agent.department()));
        }
        return searchService.search(request.situation(), request.userText(), request.department(),
                request.category(), request.clientType(), allowed, request.conversationId(),
                agent == null ? null : agent.email());
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
