package com.company.smartprocedure.controller;

import com.company.smartprocedure.dto.response.AuthResponse;
import com.company.smartprocedure.exception.BusinessException;
import com.company.smartprocedure.security.AgentPrincipal;
import com.company.smartprocedure.security.JwtAuthenticationFilter;
import com.company.smartprocedure.service.AgentService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Administration des comptes agents (administrateur uniquement). */
@RestController
@RequestMapping("/api/agents")
@Profile("!prod")
public class AgentController {

    private final AgentService agentService;

    public AgentController(AgentService agentService) {
        this.agentService = agentService;
    }

    @GetMapping
    public List<AuthResponse.AgentInfo> listAgents(
            @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
            AgentPrincipal agent) {
        if (agent != null && !agent.isAdmin()) {
            throw new BusinessException("Seul un administrateur peut consulter la liste des agents",
                    HttpStatus.FORBIDDEN);
        }
        return agentService.listAgents();
    }
}
