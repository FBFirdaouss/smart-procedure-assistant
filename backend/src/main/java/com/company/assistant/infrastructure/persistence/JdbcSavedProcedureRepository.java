package com.company.assistant.infrastructure.persistence;

import com.company.assistant.domain.model.SavedProcedure;
import com.company.assistant.domain.repository.SavedProcedureRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
@Profile("!prod")
public class JdbcSavedProcedureRepository implements SavedProcedureRepository {

    private final JdbcTemplate jdbc;

    public JdbcSavedProcedureRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void init() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS saved_procedures (
                    agent_email VARCHAR(200), document_id VARCHAR(64), title VARCHAR(500),
                    saved_at TIMESTAMP, PRIMARY KEY (agent_email, document_id))""");
    }

    @Override
    public void save(String agentEmail, String documentId, String title) {
        jdbc.update("""
                MERGE INTO saved_procedures (agent_email, document_id, title, saved_at)
                KEY(agent_email, document_id) VALUES (?,?,?,?)""",
                agentEmail, documentId, title, Timestamp.from(Instant.now()));
    }

    @Override
    public List<SavedProcedure> findByAgent(String agentEmail) {
        return jdbc.query("""
                SELECT document_id, title, saved_at FROM saved_procedures
                WHERE agent_email = ? ORDER BY saved_at DESC""",
                (rs, row) -> {
                    Timestamp ts = rs.getTimestamp("saved_at");
                    return new SavedProcedure(rs.getString("document_id"), rs.getString("title"),
                            ts == null ? Instant.now() : ts.toInstant());
                }, agentEmail);
    }

    @Override
    public void delete(String agentEmail, String documentId) {
        jdbc.update("DELETE FROM saved_procedures WHERE agent_email = ? AND document_id = ?",
                agentEmail, documentId);
    }
}
