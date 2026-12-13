package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.SavedProcedure;

import java.util.List;

public interface SavedProcedureRepository {

    void save(String agentEmail, String documentId, String title);

    List<SavedProcedure> findByAgent(String agentEmail);

    void delete(String agentEmail, String documentId);
}
