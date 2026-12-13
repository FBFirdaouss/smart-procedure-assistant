package com.company.smartprocedure.controller;

import com.company.smartprocedure.dto.response.ProcedureResponse;
import com.company.smartprocedure.exception.BusinessException;
import com.company.smartprocedure.exception.ResourceNotFoundException;
import com.company.smartprocedure.repository.DocumentRepository;
import com.company.smartprocedure.repository.SavedProcedureRepository;
import com.company.smartprocedure.repository.SearchHistoryRepository;
import com.company.smartprocedure.security.AgentPrincipal;
import com.company.smartprocedure.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Historique des recherches, feedback et « Mes procédures » de l'agent connecté. */
@RestController
@RequestMapping("/api")
public class HistoryController {

    public record FeedbackRequest(String conversationId, boolean useful, String comment) {
    }

    public record SaveRequest(String documentId) {
    }

    private final SearchHistoryRepository history;
    private final SavedProcedureRepository saved;
    private final DocumentRepository documents;

    public HistoryController(ObjectProvider<SearchHistoryRepository> history,
                             ObjectProvider<SavedProcedureRepository> saved,
                             DocumentRepository documents) {
        this.history = history.getIfAvailable();
        this.saved = saved.getIfAvailable();
        this.documents = documents;
    }

    @PostMapping("/feedback")
    public Map<String, String> feedback(@RequestBody FeedbackRequest request,
                                        @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
                                        AgentPrincipal agent) {
        requireHistory();
        history.saveFeedback(request.conversationId(),
                agent == null ? "inconnu" : agent.email(), request.useful(), request.comment());
        return Map.of("status", "saved");
    }

    @GetMapping("/conversations")
    public List<Map<String, Object>> myConversations(
            @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
            AgentPrincipal agent) {
        requireHistory();
        requireAgent(agent);
        return history.listByAgent(agent.email()).stream()
                .map(s -> Map.<String, Object>of("id", s.id(), "preview", s.preview(),
                        "createdAt", String.valueOf(s.createdAt())))
                .toList();
    }

    @GetMapping("/conversations/{id}")
    public List<Map<String, Object>> conversation(@PathVariable String id) {
        requireHistory();
        return history.history(id).stream()
                .map(m -> Map.<String, Object>of("role", m.role(), "content", m.content(),
                        "createdAt", String.valueOf(m.createdAt())))
                .toList();
    }

    @PostMapping("/saved")
    public Map<String, String> saveProcedure(@RequestBody SaveRequest request,
                                             @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
                                             AgentPrincipal agent) {
        requireSaved();
        requireAgent(agent);
        var doc = documents.findById(request.documentId())
                .orElseThrow(() -> new ResourceNotFoundException("Document introuvable : " + request.documentId()));
        saved.save(agent.email(), doc.getId(), doc.getTitle());
        return Map.of("status", "saved");
    }

    @GetMapping("/saved")
    public List<ProcedureResponse> mySavedProcedures(
            @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
            AgentPrincipal agent) {
        requireSaved();
        requireAgent(agent);
        return saved.findByAgent(agent.email()).stream()
                .map(s -> {
                    var doc = documents.findById(s.documentId()).orElse(null);
                    return new ProcedureResponse(s.documentId(), s.title(),
                            doc == null ? null : doc.getDepartment(),
                            doc == null ? null : doc.getCategory(),
                            doc == null ? null : doc.getClientTypeLabel(),
                            String.valueOf(s.savedAt()));
                })
                .toList();
    }

    @DeleteMapping("/saved/{documentId}")
    public Map<String, String> unsaveProcedure(@PathVariable String documentId,
                                               @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
                                               AgentPrincipal agent) {
        requireSaved();
        requireAgent(agent);
        saved.delete(agent.email(), documentId);
        return Map.of("status", "removed");
    }

    private void requireHistory() {
        if (history == null) {
            throw new BusinessException("Historique indisponible dans ce profil", HttpStatus.NOT_IMPLEMENTED);
        }
    }

    private void requireSaved() {
        if (saved == null) {
            throw new BusinessException("Fonction indisponible dans ce profil", HttpStatus.NOT_IMPLEMENTED);
        }
    }

    private void requireAgent(AgentPrincipal agent) {
        if (agent == null) {
            throw new BusinessException("Non connecté", HttpStatus.UNAUTHORIZED);
        }
    }
}
