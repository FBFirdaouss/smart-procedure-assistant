package com.company.smartprocedure.service;

import com.company.smartprocedure.model.Passage;

import java.util.List;
import java.util.Set;

public interface VectorSearchService {

    void index(List<Passage> passages);

    void deleteByDocumentId(String documentId);

    /**
     * Recherche des passages les plus proches du vecteur de la question.
     * Les filtres null/vides sont ignorés. allowedDepartments = filtre ACL :
     * s'il est non vide, seuls ces départements sont retournés.
     */
    List<ScoredPassage> search(List<Double> queryEmbedding, String department, String category,
                               String clientType, Set<String> allowedDepartments, int topK);

    /** Passage + score de similarité (cosine). */
    record ScoredPassage(Passage passage, double score) {
    }
}
