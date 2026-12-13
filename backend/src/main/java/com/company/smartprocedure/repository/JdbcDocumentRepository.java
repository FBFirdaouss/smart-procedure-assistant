package com.company.smartprocedure.repository;

import com.company.smartprocedure.model.Document;
import com.company.smartprocedure.model.enums.ClientType;
import com.company.smartprocedure.model.enums.DocumentStatus;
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
                    status VARCHAR(50),
                    created_at TIMESTAMP
                )""");
        try {
            jdbc.execute("ALTER TABLE documents ADD COLUMN IF NOT EXISTS status VARCHAR(50)");
        } catch (Exception ignored) {
            // Ancienne base déjà migrée ou colonne présente : CREATE ci-dessus suffit.
        }
    }

    private final RowMapper<Document> mapper = (rs, row) -> {
        var d = new Document();
        d.setId(rs.getString("id"));
        d.setTitle(rs.getString("title"));
        d.setDepartment(rs.getString("department"));
        d.setCategory(rs.getString("category"));
        d.setClientType(ClientType.fromLabel(rs.getString("client_type")));
        d.setFileName(rs.getString("file_name"));
        d.setText(rs.getString("text"));
        String status = rs.getString("status");
        d.setStatus(status == null ? DocumentStatus.PUBLISHED : DocumentStatus.valueOf(status));
        Timestamp ts = rs.getTimestamp("created_at");
        d.setCreatedAt(ts == null ? Instant.now() : ts.toInstant());
        return d;
    };

    @Override
    public Document save(Document doc) {
        jdbc.update("""
                MERGE INTO documents (id, title, department, category, client_type, file_name, text, status, created_at)
                KEY(id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                doc.getId(), doc.getTitle(), doc.getDepartment(), doc.getCategory(),
                doc.getClientTypeLabel(), doc.getFileName(), doc.getText(),
                doc.getStatus() == null ? DocumentStatus.PUBLISHED.name() : doc.getStatus().name(),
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
