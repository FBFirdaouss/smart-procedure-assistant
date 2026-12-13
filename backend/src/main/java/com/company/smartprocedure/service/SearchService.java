package com.company.smartprocedure.service;

import com.company.smartprocedure.dto.response.SearchResponse;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * Point d'entrée de la recherche intelligente pour les contrôleurs.
 * Délègue le cœur RAG (recherche + génération ancrée) à RagService.
 */
@Service
public class SearchService {

    private final RagService ragService;

    public SearchService(RagService ragService) {
        this.ragService = ragService;
    }

    public SearchResponse search(String situation, String department, String clientType,
                                 Set<String> allowedDepartments) {
        return ragService.search(situation, department, clientType, allowedDepartments);
    }

    public SearchResponse search(String situation, String userText, String department, String category,
                                 String clientType, Set<String> allowedDepartments,
                                 String conversationId, String agentEmail) {
        return ragService.search(situation, userText, department, category, clientType,
                allowedDepartments, conversationId, agentEmail);
    }
}
