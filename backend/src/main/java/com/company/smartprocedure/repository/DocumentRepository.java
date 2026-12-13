package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.Document;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository {
    Document save(Document document);

    Optional<Document> findById(String id);

    List<Document> findAll();

    void deleteById(String id);
}
