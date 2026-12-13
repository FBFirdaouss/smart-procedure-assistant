package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.Document;
import com.company.smartprocedure.model.enums.ClientType;
import com.company.smartprocedure.model.enums.DocumentStatus;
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
        e.setClientType(d.getClientTypeLabel());
        e.setFileName(d.getFileName());
        e.setText(d.getText());
        e.setStatus(d.getStatus() == null ? DocumentStatus.PUBLISHED.name() : d.getStatus().name());
        e.setCreatedAt(d.getCreatedAt());
        return e;
    }

    private Document toDomain(MongoDocumentEntity e) {
        var d = new Document(e.getTitle(), e.getDepartment(), e.getCategory(),
                ClientType.fromLabel(e.getClientType()), e.getFileName(), e.getText());
        d.setId(e.getId());
        d.setStatus(e.getStatus() == null ? DocumentStatus.PUBLISHED : DocumentStatus.valueOf(e.getStatus()));
        d.setCreatedAt(e.getCreatedAt());
        return d;
    }
}
