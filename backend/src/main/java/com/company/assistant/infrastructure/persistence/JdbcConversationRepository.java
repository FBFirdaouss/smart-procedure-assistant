package com.company.assistant.infrastructure.persistence;

import com.company.assistant.domain.model.ConversationMessage;
import com.company.assistant.domain.model.ConversationSummary;
import com.company.assistant.domain.repository.ConversationRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
@Profile("!prod")
public class JdbcConversationRepository implements ConversationRepository {

    private final JdbcTemplate jdbc;

    public JdbcConversationRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void init() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS conversations (
                    id VARCHAR(64) PRIMARY KEY, agent_email VARCHAR(200), created_at TIMESTAMP)""");
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS messages (
                    id VARCHAR(64) PRIMARY KEY, conversation_id VARCHAR(64),
                    role VARCHAR(20), content CLOB, created_at TIMESTAMP)""");
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS feedback (
                    id VARCHAR(64) PRIMARY KEY, conversation_id VARCHAR(64),
                    agent_email VARCHAR(200), useful BOOLEAN, comment VARCHAR(1000), created_at TIMESTAMP)""");
    }

    @Override
    public String createConversation(String agentEmail) {
        String id = UUID.randomUUID().toString();
        jdbc.update("INSERT INTO conversations (id, agent_email, created_at) VALUES (?,?,?)",
                id, agentEmail, Timestamp.from(Instant.now()));
        return id;
    }

    @Override
    public void addMessage(String conversationId, String role, String content) {
        jdbc.update("INSERT INTO messages (id, conversation_id, role, content, created_at) VALUES (?,?,?,?,?)",
                UUID.randomUUID().toString(), conversationId, role, content, Timestamp.from(Instant.now()));
    }

    @Override
    public List<ConversationMessage> history(String conversationId) {
        return jdbc.query("""
                SELECT role, content, created_at FROM messages
                WHERE conversation_id = ? ORDER BY created_at, id""",
                (rs, row) -> {
                    Timestamp ts = rs.getTimestamp("created_at");
                    return new ConversationMessage(rs.getString("role"), rs.getString("content"),
                            ts == null ? Instant.now() : ts.toInstant());
                }, conversationId);
    }

    @Override
    public List<ConversationSummary> listByAgent(String agentEmail) {
        List<ConversationSummary> summaries = jdbc.query("""
                SELECT id, created_at FROM conversations
                WHERE agent_email = ? ORDER BY created_at DESC""",
                (rs, row) -> {
                    Timestamp ts = rs.getTimestamp("created_at");
                    return new ConversationSummary(rs.getString("id"),
                            ts == null ? Instant.now() : ts.toInstant(), "");
                }, agentEmail);
        return summaries.stream().map(s -> {
            List<String> first = jdbc.queryForList("""
                    SELECT content FROM messages WHERE conversation_id = ? AND role = 'agent'
                    ORDER BY created_at, id LIMIT 1""", String.class, s.id());
            String preview = first.isEmpty() ? "(sans question)" : first.get(0);
            if (preview.length() > 90) preview = preview.substring(0, 90) + "…";
            return new ConversationSummary(s.id(), s.createdAt(), preview);
        }).toList();
    }

    @Override
    public void saveFeedback(String conversationId, String agentEmail, boolean useful, String comment) {
        jdbc.update("INSERT INTO feedback (id, conversation_id, agent_email, useful, comment, created_at) VALUES (?,?,?,?,?,?)",
                UUID.randomUUID().toString(), conversationId, agentEmail, useful, comment,
                Timestamp.from(Instant.now()));
    }
}
