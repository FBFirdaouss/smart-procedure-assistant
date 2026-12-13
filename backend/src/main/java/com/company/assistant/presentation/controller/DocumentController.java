package com.company.assistant.presentation.controller;

import com.company.assistant.application.DocumentIngestionService;
import com.company.assistant.domain.model.AgentPrincipal;
import com.company.assistant.domain.model.Document;
import com.company.assistant.domain.repository.DocumentRepository;
import com.company.assistant.domain.repository.VectorSearchRepository;
import com.company.assistant.presentation.dto.DocumentResponse;
import com.company.assistant.presentation.dto.DocumentTextRequest;
import com.company.assistant.presentation.security.AuthFilter;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentIngestionService ingestion;
    private final DocumentRepository documents;
    private final VectorSearchRepository vectors;

    public DocumentController(DocumentIngestionService ingestion, DocumentRepository documents,
                              VectorSearchRepository vectors) {
        this.ingestion = ingestion;
        this.documents = documents;
        this.vectors = vectors;
    }

    /** Import d'un fichier (PDF, txt, docx) : extraction Tika + chunking + indexation. Admin uniquement. */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentResponse upload(@RequestParam("file") MultipartFile file,
                                   @RequestParam(required = false) String title,
                                   @RequestParam(required = false) String department,
                                   @RequestParam(required = false) String category,
                                   @RequestParam(required = false) String clientType,
                                   @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false)
                                   AgentPrincipal agent) {
        requireAdmin(agent);
        try {
            String name = file.getOriginalFilename();
            String t = (title == null || title.isBlank()) ? name : title;
            Document doc = ingestion.indexFile(t, department, category, clientType,
                    name, file.getInputStream());
            return DocumentResponse.from(doc);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Création directe depuis un texte (tests, démonstration, saisie manuelle). Admin uniquement. */
    @PostMapping("/text")
    public DocumentResponse createFromText(@Valid @RequestBody DocumentTextRequest request,
                                           @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false)
                                           AgentPrincipal agent) {
        requireAdmin(agent);
        Document doc = ingestion.indexText(request.title(), request.department(), request.category(),
                request.clientType(), request.title(), request.text());
        return DocumentResponse.from(doc);
    }

    @GetMapping
    public List<DocumentResponse> list() {
        return documents.findAll().stream().map(DocumentResponse::from).toList();
    }

    /** Détail avec texte intégral du document. */
    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        Document doc = documents.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document introuvable : " + id));
        var base = DocumentResponse.from(doc);
        return Map.of(
                "id", base.id(), "title", base.title(), "department", nullToEmpty(base.department()),
                "category", nullToEmpty(base.category()), "clientType", nullToEmpty(base.clientType()),
                "fileName", nullToEmpty(base.fileName()), "createdAt", String.valueOf(base.createdAt()),
                "text", doc.getText() == null ? "" : doc.getText());
    }

    /** Suppression d'un document et de ses passages indexés. Admin uniquement. */
    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable String id,
                                      @RequestAttribute(value = AuthFilter.AGENT_ATTRIBUTE, required = false)
                                      AgentPrincipal agent) {
        requireAdmin(agent);
        documents.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document introuvable : " + id));
        vectors.deleteByDocumentId(id);
        documents.deleteById(id);
        return Map.of("status", "deleted", "id", id);
    }

    @GetMapping("/departments")
    public Set<String> departments() {
        return documents.findAll().stream().map(Document::getDepartment)
                .filter(d -> d != null && !d.isBlank()).collect(Collectors.toSet());
    }

    private void requireAdmin(AgentPrincipal agent) {
        // agent == null uniquement en profil prod (auth externe future) : on laisse passer.
        if (agent != null && !agent.isAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Seul un administrateur peut modifier le corpus documentaire");
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
