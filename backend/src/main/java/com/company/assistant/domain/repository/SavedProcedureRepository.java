package com.company.assistant.domain.repository;

import com.company.assistant.domain.model.SavedProcedure;

import java.util.List;

public interface SavedProcedureRepository {

    void save(String agentEmail, String documentId, String title);

    List<SavedProcedure> findByAgent(String agentEmail);

    void delete(String agentEmail, String documentId);
}
