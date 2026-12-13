package com.company.assistant.infrastructure.persistence;

import com.company.assistant.domain.model.Document;
import com.company.assistant.domain.repository.DocumentRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** Persistance locale H2 (fichier) — aucun serveur requis. Profil par défaut (!prod). */
@Repository
@Profile("!prod")
public class JdbcDocumentRepository implements DocumentRepository {

    private final JdbcTemplate jdbc;

    public JdbcDocumentRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void init() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS documents (
                    id VARCHAR(64) PRIMARY KEY,
                    title VARCHAR(500),
                    department VARCHAR(200),
                    category VARCHAR(200),
                    client_type VARCHAR(200),
                    file_name VARCHAR(500),
                    text CLOB,
                    created_at TIMESTAMP
                )""");
    }

    private final RowMapper<Document> mapper = (rs, row) -> {
        var d = new Document();
        d.setId(rs.getString("id"));
        d.setTitle(rs.getString("title"));
        d.setDepartment(rs.getString("department"));
        d.setCategory(rs.getString("category"));
        d.setClientType(rs.getString("client_type"));
        d.setFileName(rs.getString("file_name"));
        d.setText(rs.getString("text"));
        Timestamp ts = rs.getTimestamp("created_at");
        d.setCreatedAt(ts == null ? Instant.now() : ts.toInstant());
        return d;
    };

    @Override
    public Document save(Document doc) {
        jdbc.update("""
                MERGE INTO documents (id, title, department, category, client_type, file_name, text, created_at)
                KEY(id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                doc.getId(), doc.getTitle(), doc.getDepartment(), doc.getCategory(),
                doc.getClientType(), doc.getFileName(), doc.getText(),
                Timestamp.from(doc.getCreatedAt() == null ? Instant.now() : doc.getCreatedAt()));
        return doc;
    }

    @Override
    public Optional<Document> findById(String id) {
        return jdbc.query("SELECT * FROM documents WHERE id = ?", mapper, id).stream().findFirst();
    }

    @Override
    public List<Document> findAll() {
        return jdbc.query("SELECT * FROM documents ORDER BY created_at", mapper);
    }

    @Override
    public void deleteById(String id) {
        jdbc.update("DELETE FROM documents WHERE id = ?", id);
    }
}
