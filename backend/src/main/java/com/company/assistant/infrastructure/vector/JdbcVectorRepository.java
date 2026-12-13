package com.company.assistant.infrastructure.vector;

import com.company.assistant.domain.model.Passage;
import com.company.assistant.domain.repository.VectorSearchRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

/**
 * Recherche vectorielle locale et persistante (H2 fichier) : les embeddings
 * sont stockés en base, la similarité cosinus est calculée en Java.
 * Remplace ChromaDB tant que Docker n'est pas utilisé.
 */
@Repository
@Profile("!prod")
public class JdbcVectorRepository implements VectorSearchRepository {

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper = new ObjectMapper();

    public JdbcVectorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @PostConstruct
    public void init() {
        jdbc.execute("""
                CREATE TABLE IF NOT EXISTS passages (
                    id VARCHAR(200) PRIMARY KEY,
                    document_id VARCHAR(64),
                    document_title VARCHAR(500),
                    department VARCHAR(200),
                    category VARCHAR(200),
                    client_type VARCHAR(200),
                    chunk_index INT,
                    text CLOB,
                    embedding CLOB
                )""");
    }

    @Override
    public void index(List<Passage> passages) {
        for (Passage p : passages) {
            try {
                jdbc.update("""
                        MERGE INTO passages (id, document_id, document_title, department, category,
                                             client_type, chunk_index, text, embedding)
                        KEY(id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)""",
                        p.id(), p.documentId(), p.documentTitle(), p.department(), p.category(),
                        p.clientType(), p.chunkIndex(), p.text(), mapper.writeValueAsString(p.embedding()));
            } catch (Exception e) {
                throw new IllegalStateException("Indexation impossible pour " + p.id(), e);
            }
        }
    }

    @Override
    public void deleteByDocumentId(String documentId) {
        jdbc.update("DELETE FROM passages WHERE document_id = ?", documentId);
    }

    @Override
    public List<ScoredPassage> search(List<Double> query, String department, String category, String clientType,
                                      Set<String> allowedDepartments, int topK) {
        List<ScoredPassage> scored = new ArrayList<>();
        jdbc.query("SELECT * FROM passages", rs -> {
            String dept = rs.getString("department");
            if (allowedDepartments != null && !allowedDepartments.isEmpty()
                    && !allowedDepartments.contains(dept)) return;
            if (department != null && !department.isBlank() && !department.equals(dept)) return;
            if (category != null && !category.isBlank() && !category.equals(rs.getString("category"))) return;
            String ct = rs.getString("client_type");
            if (clientType != null && !clientType.isBlank() && ct != null && !clientType.equals(ct)) return;
            List<Double> emb;
            try {
                emb = mapper.readValue(rs.getString("embedding"), new TypeReference<>() {});
            } catch (Exception e) {
                return;
            }
            Passage p = new Passage(rs.getString("id"), rs.getString("document_id"),
                    rs.getString("document_title"), dept, rs.getString("category"), ct,
                    rs.getInt("chunk_index"), rs.getString("text"), emb);
            scored.add(new ScoredPassage(p, cosine(query, emb)));
        });
        scored.sort(Comparator.comparingDouble(ScoredPassage::score).reversed());
        return scored.stream().limit(topK).toList();
    }

    static double cosine(List<Double> a, List<Double> b) {
        if (a == null || b == null) return 0.0;
        int n = Math.min(a.size(), b.size());
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < n; i++) {
            dot += a.get(i) * b.get(i);
            na += a.get(i) * a.get(i);
            nb += b.get(i) * b.get(i);
        }
        return (na == 0 || nb == 0) ? 0.0 : dot / (Math.sqrt(na) * Math.sqrt(nb));
    }
}
