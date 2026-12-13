package com.company.assistant.application;

import com.company.assistant.domain.model.Document;
import com.company.assistant.domain.model.Passage;
import com.company.assistant.domain.port.EmbeddingPort;
import com.company.assistant.domain.port.TextExtractionPort;
import com.company.assistant.domain.repository.DocumentRepository;
import com.company.assistant.domain.repository.VectorSearchRepository;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/** Extraction -> chunking -> embeddings -> indexation vectorielle. */
@Service
public class DocumentIngestionService {

    private static final int CHUNK_SIZE = 800;
    private static final int OVERLAP = 100;

    private final TextExtractionPort extraction;
    private final EmbeddingPort embedding;
    private final DocumentRepository documents;
    private final VectorSearchRepository vectorStore;

    public DocumentIngestionService(TextExtractionPort extraction, EmbeddingPort embedding,
                                    DocumentRepository documents, VectorSearchRepository vectorStore) {
        this.extraction = extraction;
        this.embedding = embedding;
        this.documents = documents;
        this.vectorStore = vectorStore;
    }

    public Document indexFile(String title, String department, String category, String clientType,
                              String fileName, InputStream input) {
        String text = extraction.extract(input, fileName);
        return indexText(title, department, category, clientType, fileName, text);
    }

    public Document indexText(String title, String department, String category, String clientType,
                              String fileName, String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Document vide : aucun texte extractible.");
        }
        Document doc = new Document(title, department, category, clientType, fileName, text);
        documents.save(doc);

        List<String> chunks = chunk(text);
        List<Passage> passages = new ArrayList<>();
        for (int i = 0; i < chunks.size(); i++) {
            String chunkText = chunks.get(i);
            passages.add(new Passage(
                    doc.getId() + "#" + i, doc.getId(), title, department, category, clientType,
                    i, chunkText, embedding.embed(chunkText)));
        }
        vectorStore.index(passages);
        return doc;
    }

    /** Découpage par paragraphes, regroupés jusqu'à ~800 caractères, avec recouvrement. */
    static List<String> chunk(String text) {
        List<String> chunks = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String paragraph : text.split("\\R{2,}")) {
            String p = paragraph.trim();
            if (p.isEmpty()) continue;
            if (!current.isEmpty() && current.length() + p.length() > CHUNK_SIZE) {
                chunks.add(current.toString().trim());
                String tail = current.length() > OVERLAP
                        ? current.substring(current.length() - OVERLAP) : "";
                current = new StringBuilder(tail);
            }
            current.append(p).append("\n\n");
            while (current.length() > CHUNK_SIZE * 2) {
                chunks.add(current.substring(0, CHUNK_SIZE).trim());
                current.delete(0, CHUNK_SIZE - OVERLAP);
            }
        }
        if (!current.isEmpty()) chunks.add(current.toString().trim());
        return chunks.stream().filter(c -> !c.isBlank()).toList();
    }
}
