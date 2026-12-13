package com.company.assistant.domain.repository;

import com.company.assistant.domain.model.Document;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository {
    Document save(Document document);

    Optional<Document> findById(String id);

    List<Document> findAll();

    void deleteById(String id);
}
