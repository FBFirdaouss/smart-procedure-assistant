package com.company.assistant.infrastructure.persistence;

import com.company.assistant.domain.model.Document;
import com.company.assistant.domain.repository.DocumentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Profil demo : aucun serveur externe requis. */
@Repository
@Profile("demo")
public class InMemoryDocumentRepository implements DocumentRepository {

    private final Map<String, Document> store = new ConcurrentHashMap<>();

    @Override
    public Document save(Document document) {
        store.put(document.getId(), document);
        return document;
    }

    @Override
    public Optional<Document> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Document> findAll() {
        return List.copyOf(store.values());
    }

    @Override
    public void deleteById(String id) {
        store.remove(id);
    }
}
