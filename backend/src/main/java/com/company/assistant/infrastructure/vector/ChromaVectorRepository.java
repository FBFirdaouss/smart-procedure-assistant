package com.company.assistant.infrastructure.vector;

import com.company.assistant.domain.model.Passage;
import com.company.assistant.domain.repository.VectorSearchRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Profil prod (plus tard) : stockage vectoriel ChromaDB via son API REST v1.
 * Serveur attendu sur http://localhost:8000 (Docker optionnel, voir optional/).
 */
@Repository
@Profile("prod")
public class ChromaVectorRepository implements VectorSearchRepository {

    private final RestClient http;
    private final String collection;
    private final ObjectMapper mapper = new ObjectMapper();
    private final AtomicBoolean ensured = new AtomicBoolean(false);

    public ChromaVectorRepository(@Value("${chroma.base-url}") String baseUrl,
                                  @Value("${chroma.collection}") String collection) {
        this.http = RestClient.builder().baseUrl(baseUrl).build();
        this.collection = collection;
    }

    @Override
    public void index(List<Passage> passages) {
        ensureCollection();
        List<String> ids = new ArrayList<>();
        List<List<Double>> embeddings = new ArrayList<>();
        List<String> documents = new ArrayList<>();
        List<Map<String, Object>> metadatas = new ArrayList<>();
        for (Passage p : passages) {
            ids.add(p.id());
            embeddings.add(p.embedding());
            documents.add(p.text());
            Map<String, Object> meta = new HashMap<>();
            meta.put("documentId", p.documentId());
            meta.put("documentTitle", p.documentTitle());
            meta.put("department", p.department() == null ? "" : p.department());
            meta.put("category", p.category() == null ? "" : p.category());
            meta.put("clientType", p.clientType() == null ? "" : p.clientType());
            meta.put("chunkIndex", p.chunkIndex());
            metadatas.add(meta);
        }
        http.post().uri("/api/v1/collections/{name}/add", collection)
                .body(Map.of("ids", ids, "embeddings", embeddings, "documents", documents, "metadatas", metadatas))
                .retrieve().toBodilessEntity();
    }

    @Override
    public void deleteByDocumentId(String documentId) {
        ensureCollection();
        http.post().uri("/api/v1/collections/{name}/delete", collection)
                .body(Map.of("where", Map.of("documentId", documentId)))
                .retrieve().toBodilessEntity();
    }

    @Override
    public List<ScoredPassage> search(List<Double> query, String department, String category, String clientType,
                                      Set<String> allowedDepartments, int topK) {
        ensureCollection();
        Map<String, Object> body = new HashMap<>();
        body.put("query_embeddings", List.of(query));
        body.put("n_results", Math.max(topK * 3, topK));
        body.put("include", List.of("documents", "metadatas", "distances"));
        if (department != null && !department.isBlank()) {
            body.put("where", Map.of("department", department));
        }
        JsonNode resp = http.post().uri("/api/v1/collections/{name}/query", collection)
                .body(body).retrieve().body(JsonNode.class);
        if (resp == null || !resp.has("ids")) return List.of();

        List<ScoredPassage> out = new ArrayList<>();
        JsonNode ids = resp.get("ids").get(0);
        JsonNode docs = resp.get("documents").get(0);
        JsonNode metas = resp.get("metadatas").get(0);
        JsonNode dists = resp.get("distances").get(0);
        for (int i = 0; i < ids.size(); i++) {
            JsonNode meta = metas.get(i);
            String dept = meta.path("department").asText("");
            if (allowedDepartments != null && !allowedDepartments.isEmpty()
                    && !allowedDepartments.contains(dept)) continue;
            String ct = meta.path("clientType").asText("");
            if (clientType != null && !clientType.isBlank() && !ct.isBlank() && !clientType.equals(ct)) continue;
            String cat = meta.path("category").asText("");
            if (category != null && !category.isBlank() && !category.equals(cat)) continue;
            Passage p = new Passage(ids.get(i).asText(), meta.path("documentId").asText(""),
                    meta.path("documentTitle").asText(""), dept, meta.path("category").asText(""),
                    ct, meta.path("chunkIndex").asInt(0), docs.get(i).asText(""), List.of());
            double distance = dists.get(i).asDouble(1.0);
            out.add(new ScoredPassage(p, Math.max(0.0, 1.0 - distance)));
            if (out.size() >= topK) break;
        }
        return out;
    }

    private void ensureCollection() {
        if (ensured.get()) return;
        try {
            http.get().uri("/api/v1/collections/{name}", collection).retrieve().toBodilessEntity();
        } catch (Exception notFound) {
            http.post().uri("/api/v1/collections")
                    .body(Map.of("name", collection, "get_or_create", true))
                    .retrieve().toBodilessEntity();
        }
        ensured.set(true);
    }
}
