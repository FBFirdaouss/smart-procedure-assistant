package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.Agent;

import java.util.List;
import java.util.Optional;

public interface AgentRepository {

    Optional<Agent> findByEmail(String email);

    List<Agent> findAll();

    boolean exists();

    void createUser(String email, String name, String department, String role, String password);

    boolean checkPassword(Agent agent, String password);

    void changePassword(Agent agent, String newPassword);
}
