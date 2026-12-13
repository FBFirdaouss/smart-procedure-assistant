package com.company.smartprocedure.controller;

import com.company.smartprocedure.dto.request.DocumentUploadRequest;
import com.company.smartprocedure.dto.response.DocumentResponse;
import com.company.smartprocedure.exception.BusinessException;
import com.company.smartprocedure.model.Document;
import com.company.smartprocedure.security.AgentPrincipal;
import com.company.smartprocedure.security.JwtAuthenticationFilter;
import com.company.smartprocedure.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    /** Import d'un fichier (PDF, txt, docx) : extraction Tika + chunking + indexation. Admin uniquement. */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentResponse upload(@RequestParam("file") MultipartFile file,
                                   @RequestParam(required = false) String title,
                                   @RequestParam(required = false) String department,
                                   @RequestParam(required = false) String category,
                                   @RequestParam(required = false) String clientType,
                                   @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
                                   AgentPrincipal agent) {
        requireAdmin(agent);
        try {
            String name = file.getOriginalFilename();
            String t = (title == null || title.isBlank()) ? name : title;
            Document doc = documentService.indexFile(t, department, category, clientType,
                    name, file.getInputStream());
            return DocumentResponse.from(doc);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Création directe depuis un texte (tests, démonstration, saisie manuelle). Admin uniquement. */
    @PostMapping("/text")
    public DocumentResponse createFromText(@Valid @RequestBody DocumentUploadRequest request,
                                           @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
                                           AgentPrincipal agent) {
        requireAdmin(agent);
        Document doc = documentService.indexText(request.title(), request.department(), request.category(),
                request.clientType(), request.title(), request.text());
        return DocumentResponse.from(doc);
    }

    @GetMapping
    public List<DocumentResponse> list() {
        return documentService.listDocuments().stream().map(DocumentResponse::from).toList();
    }

    /** Détail avec texte intégral du document. */
    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable String id) {
        Document doc = documentService.getDocument(id);
        var base = DocumentResponse.from(doc);
        return Map.of(
                "id", base.id(), "title", base.title(), "department", nullToEmpty(base.department()),
                "category", nullToEmpty(base.category()), "clientType", nullToEmpty(base.clientType()),
                "fileName", nullToEmpty(base.fileName()), "status", nullToEmpty(base.status()),
                "createdAt", String.valueOf(base.createdAt()),
                "text", doc.getText() == null ? "" : doc.getText());
    }

    /** Suppression d'un document et de ses passages indexés. Admin uniquement. */
    @DeleteMapping("/{id}")
    public Map<String, String> delete(@PathVariable String id,
                                      @RequestAttribute(value = JwtAuthenticationFilter.AGENT_ATTRIBUTE, required = false)
                                      AgentPrincipal agent) {
        requireAdmin(agent);
        documentService.deleteDocument(id);
        return Map.of("status", "deleted", "id", id);
    }

    private void requireAdmin(AgentPrincipal agent) {
        // agent == null uniquement en profil prod (auth externe future) : on laisse passer.
        if (agent != null && !agent.isAdmin()) {
            throw new BusinessException("Seul un administrateur peut modifier le corpus documentaire",
                    HttpStatus.FORBIDDEN);
        }
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
