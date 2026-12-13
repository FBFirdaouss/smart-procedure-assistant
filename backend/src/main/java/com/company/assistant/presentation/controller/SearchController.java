package com.company.assistant.presentation.controller;

import com.company.assistant.application.SearchOrchestrator;
import com.company.assistant.domain.model.AgentPrincipal;
import com.company.assistant.domain.model.Document;
import com.company.assistant.domain.repository.ConversationRepository;
import com.company.assistant.domain.repository.DocumentRepository;
import com.company.assistant.domain.repository.SavedProcedureRepository;
import com.company.assistant.presentation.dto.SearchRequest;
import com.company.assistant.presentation.dto.SearchResponse;
import com.company.assistant.presentation.security.AuthFilter;
import jakarta.validation.Valid;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class SearchController {

    public record FeedbackRequest(String conversationId, boolean useful, String comment) {
    }

    private final SearchOrchestrator search;
    private final DocumentRepository documents;
    private final ConversationRepository conversations;
    private final SavedProcedureRepository saved;

    public SearchController(SearchOrchestrator search, DocumentRepository documents,
                            ObjectProvider<ConversationRepository> conversations,
                            ObjectProvider<SavedProcedureRepository> saved) {
        this.search = search;
        this.documents = documents;
        this.conversations = conversations.getIfAvailable();
        this.saved = saved.getIfAvailable();
    }

    @PostMapping("/search")
    public SearchResponse search(@Valid @RequestBody SearchRequest request,
                                 @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false)
                                 AgentPrincipal agent) {
        // Droits d'accès issus de la session (jamais du client) : admin = tout,
        // agent = uniquement son département.
        Set<String> allowed = null;
        if (agent != null && !agent.isAdmin()) {
            allowed = new HashSet<>(Set.of(agent.department()));
        }
        var result = search.search(request.situation(), request.userText(), request.department(),
                request.category(), request.clientType(), allowed, request.conversationId(),
                agent == null ? null : agent.email());
        return SearchResponse.from(result);
    }

    @PostMapping("/feedback")
    public Map<String, String> feedback(@RequestBody FeedbackRequest request,
                                        @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false)
                                        AgentPrincipal agent) {
        requireConversations();
        conversations.saveFeedback(request.conversationId(),
                agent == null ? "inconnu" : agent.email(), request.useful(), request.comment());
        return Map.of("status", "saved");
    }

    @GetMapping("/conversations")
    public List<Map<String, Object>> myConversations(
            @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false) AgentPrincipal agent) {
        requireConversations();
        if (agent == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        return conversations.listByAgent(agent.email()).stream()
                .map(s -> Map.<String, Object>of("id", s.id(), "preview", s.preview(),
                        "createdAt", String.valueOf(s.createdAt())))
                .toList();
    }

    public record SaveRequest(String documentId) {
    }

    @PostMapping("/saved")
    public Map<String, String> saveProcedure(@RequestBody SaveRequest request,
                                             @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false)
                                             AgentPrincipal agent) {
        if (saved == null) throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Fonction indisponible dans ce profil");
        if (agent == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        var doc = documents.findById(request.documentId())
                .orElseThrow(() -> new IllegalArgumentException("Document introuvable : " + request.documentId()));
        saved.save(agent.email(), doc.getId(), doc.getTitle());
        return Map.of("status", "saved");
    }

    @GetMapping("/saved")
    public List<Map<String, Object>> mySavedProcedures(
            @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false) AgentPrincipal agent) {
        if (saved == null) throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Fonction indisponible dans ce profil");
        if (agent == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        return saved.findByAgent(agent.email()).stream()
                .map(s -> Map.<String, Object>of("documentId", s.documentId(), "title", s.title(),
                        "savedAt", String.valueOf(s.savedAt())))
                .toList();
    }

    @DeleteMapping("/saved/{documentId}")
    public Map<String, String> unsaveProcedure(@PathVariable String documentId,
                                               @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false)
                                               AgentPrincipal agent) {
        if (saved == null) throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Fonction indisponible dans ce profil");
        if (agent == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non connecté");
        saved.delete(agent.email(), documentId);
        return Map.of("status", "removed");
    }

    @GetMapping("/conversations/{id}")
    public List<Map<String, Object>> conversation(@PathVariable String id) {
        requireConversations();
        return conversations.history(id).stream()
                .map(m -> Map.<String, Object>of("role", m.role(), "content", m.content(),
                        "createdAt", String.valueOf(m.createdAt())))
                .toList();
    }

    @GetMapping("/departments")
    public Set<String> departments() {
        return documents.findAll().stream().map(Document::getDepartment)
                .filter(d -> d != null && !d.isBlank()).collect(Collectors.toSet());
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    private void requireConversations() {
        if (conversations == null) {
            throw new ResponseStatusException(HttpStatus.NOT_IMPLEMENTED, "Conversations indisponibles dans ce profil");
        }
    }
}
