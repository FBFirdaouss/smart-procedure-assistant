package com.company.smartprocedure.integration;

import com.company.smartprocedure.service.DocumentIndexingService;
import com.company.smartprocedure.security.AgentPrincipal;
import com.company.smartprocedure.service.LocalEmbeddingService;
import com.company.smartprocedure.repository.JdbcAgentRepository;
import com.company.smartprocedure.security.JwtService;
import com.company.smartprocedure.service.DocumentExtractionService;
import com.company.smartprocedure.repository.JdbcSearchHistoryRepository;
import com.company.smartprocedure.repository.JdbcDocumentRepository;
import com.company.smartprocedure.repository.JdbcVectorSearchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class LocalPersistenceTest {

    private JdbcDocumentRepository documents;
    private JdbcVectorSearchRepository vectors;
    private JdbcAgentRepository users;
    private JdbcSearchHistoryRepository conversations;
    private com.company.smartprocedure.repository.JdbcSavedProcedureRepository savedRepo;
    private DocumentIndexingService ingestion;

    @BeforeEach
    void setUp() {
        var ds = new DriverManagerDataSource("jdbc:h2:mem:persist_test;DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(ds);
        documents = new JdbcDocumentRepository(jdbc);
        vectors = new JdbcVectorSearchRepository(jdbc);
        users = new JdbcAgentRepository(jdbc);
        conversations = new JdbcSearchHistoryRepository(jdbc);
        savedRepo = new com.company.smartprocedure.repository.JdbcSavedProcedureRepository(jdbc);
        documents.init();
        vectors.init();
        users.init();
        conversations.init();
        savedRepo.init();
        ingestion = new DocumentIndexingService(new DocumentExtractionService(),
                new LocalEmbeddingService(), documents, vectors);
    }

    @Test
    void documentsAndVectorsPersistInLocalDb() {
        var doc = ingestion.indexText("Guide de résiliation", "Service Client", "Résiliation",
                "Particulier", "Guide.pdf",
                "Vérifier la date de début du contrat. Vérifier les conditions d'engagement du client.");

        assertTrue(documents.findById(doc.getId()).isPresent());
        var embedding = new LocalEmbeddingService();
        var hits = vectors.search(embedding.embed("résilier abonnement engagement"),
                null, null, null, Set.of("Service Client"), 5);
        assertFalse(hits.isEmpty());
        assertEquals(doc.getId(), hits.get(0).passage().documentId());

        // Filtre ACL : autre département -> aucun résultat
        assertTrue(vectors.search(embedding.embed("résilier abonnement engagement"),
                null, null, null, Set.of("Informatique"), 5).isEmpty());

        vectors.deleteByDocumentId(doc.getId());
        documents.deleteById(doc.getId());
        assertTrue(documents.findById(doc.getId()).isEmpty());
        assertTrue(vectors.search(embedding.embed("résilier"), null, null, null, null, 5).isEmpty());
    }

    @Test
    void usersAndConversationsPersist() {
        users.createUser("agent@company.local", "Agent Test", "Service Client", "AGENT", "agent123");
        var user = users.findByEmail("agent@company.local").orElseThrow();
        assertTrue(users.checkPassword(user, "agent123"));
        assertFalse(users.checkPassword(user, "mauvais"));

        String convId = conversations.createConversation("agent@company.local");
        conversations.addMessage(convId, "agent", "question");
        conversations.addMessage(convId, "assistant", "réponse");
        var history = conversations.history(convId);
        assertEquals(2, history.size());
        assertEquals("agent", history.get(0).role());
        conversations.saveFeedback(convId, "agent@company.local", true, "ok");
        var summaries = conversations.listByAgent("agent@company.local");
        assertEquals(1, summaries.size());
        assertEquals("question", summaries.get(0).preview());

        savedRepo.save("agent@company.local", "doc-1", "Guide de résiliation");
        assertEquals(1, savedRepo.findByAgent("agent@company.local").size());
        assertTrue(savedRepo.findByAgent("autre@company.local").isEmpty());
        savedRepo.delete("agent@company.local", "doc-1");
        assertTrue(savedRepo.findByAgent("agent@company.local").isEmpty());
    }
}
