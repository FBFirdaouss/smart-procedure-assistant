package com.company.assistant.infrastructure.persistence;

import com.company.assistant.domain.model.Document;
import com.company.assistant.domain.repository.DocumentRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/** Profil prod : persistance MongoDB. */
@Repository
@Profile("prod")
public class MongoDocumentRepository implements DocumentRepository {

    private final MongoTemplate mongo;

    public MongoDocumentRepository(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    @Override
    public Document save(Document doc) {
        MongoDocumentEntity e = toEntity(doc);
        mongo.save(e);
        doc.setId(e.getId());
        return doc;
    }

    @Override
    public Optional<Document> findById(String id) {
        return Optional.ofNullable(mongo.findById(id, MongoDocumentEntity.class)).map(this::toDomain);
    }

    @Override
    public List<Document> findAll() {
        return mongo.findAll(MongoDocumentEntity.class).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(String id) {
        mongo.remove(mongo.findById(id, MongoDocumentEntity.class));
    }

    private MongoDocumentEntity toEntity(Document d) {
        var e = new MongoDocumentEntity();
        e.setId(d.getId());
        e.setTitle(d.getTitle());
        e.setDepartment(d.getDepartment());
        e.setCategory(d.getCategory());
        e.setClientType(d.getClientType());
        e.setFileName(d.getFileName());
        e.setText(d.getText());
        e.setCreatedAt(d.getCreatedAt());
        return e;
    }

    private Document toDomain(MongoDocumentEntity e) {
        var d = new Document(e.getTitle(), e.getDepartment(), e.getCategory(),
                e.getClientType(), e.getFileName(), e.getText());
        d.setId(e.getId());
        d.setCreatedAt(e.getCreatedAt());
        return d;
    }
}
