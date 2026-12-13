package com.company.assistant.infrastructure.vector;

import com.company.assistant.domain.model.Passage;
import com.company.assistant.domain.repository.VectorSearchRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/** Profil demo : recherche cosinus en mémoire. Remplacé par ChromaDB en prod. */
@Repository
@Profile("demo")
public class InMemoryVectorRepository implements VectorSearchRepository {

    private final List<Passage> passages = new CopyOnWriteArrayList<>();

    @Override
    public void index(List<Passage> toIndex) {
        passages.addAll(toIndex);
    }

    @Override
    public void deleteByDocumentId(String documentId) {
        passages.removeIf(p -> p.documentId().equals(documentId));
    }

    @Override
    public List<ScoredPassage> search(List<Double> query, String department, String category, String clientType,
                                      Set<String> allowedDepartments, int topK) {
        List<ScoredPassage> scored = new ArrayList<>();
        for (Passage p : passages) {
            if (allowedDepartments != null && !allowedDepartments.isEmpty()
                    && !allowedDepartments.contains(p.department())) continue;
            if (department != null && !department.isBlank() && !department.equals(p.department())) continue;
            if (category != null && !category.isBlank() && !category.equals(p.category())) continue;
            if (clientType != null && !clientType.isBlank() && p.clientType() != null
                    && !clientType.equals(p.clientType())) continue;
            scored.add(new ScoredPassage(p, cosine(query, p.embedding())));
        }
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
