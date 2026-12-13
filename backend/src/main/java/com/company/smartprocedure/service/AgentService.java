package com.company.smartprocedure.service;

import com.company.smartprocedure.dto.response.AuthResponse;
import com.company.smartprocedure.repository.AgentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.List;

/** Consultation des comptes agents (administration). */
@Service
@Profile("!prod")
public class AgentService {

    private final AgentRepository agents;

    public AgentService(AgentRepository agents) {
        this.agents = agents;
    }

    public List<AuthResponse.AgentInfo> listAgents() {
        return agents.findAll().stream().map(AuthResponse.AgentInfo::from).toList();
    }
}
