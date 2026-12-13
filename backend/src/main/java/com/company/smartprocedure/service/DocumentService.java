package com.company.smartprocedure.service;

import com.company.smartprocedure.exception.ResourceNotFoundException;
import com.company.smartprocedure.model.Document;
import com.company.smartprocedure.repository.DocumentRepository;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

/** Gestion des documents de procédure : indexation (déléguée), consultation, suppression. */
@Service
public class DocumentService {

    private final DocumentIndexingService indexing;
    private final DocumentRepository documents;
    private final VectorSearchService vectorStore;

    public DocumentService(DocumentIndexingService indexing, DocumentRepository documents,
                           VectorSearchService vectorStore) {
        this.indexing = indexing;
        this.documents = documents;
        this.vectorStore = vectorStore;
    }

    public Document indexFile(String title, String department, String category, String clientType,
                              String fileName, InputStream input) {
        return indexing.indexFile(title, department, category, clientType, fileName, input);
    }

    public Document indexText(String title, String department, String category, String clientType,
                              String fileName, String text) {
        return indexing.indexText(title, department, category, clientType, fileName, text);
    }

    public List<Document> listDocuments() {
        return documents.findAll();
    }

    public Document getDocument(String id) {
        return documents.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document introuvable : " + id));
    }

    /** Suppression du document et de ses passages indexés. */
    public void deleteDocument(String id) {
        getDocument(id); // 404 si absent
        vectorStore.deleteByDocumentId(id);
        documents.deleteById(id);
    }
}
