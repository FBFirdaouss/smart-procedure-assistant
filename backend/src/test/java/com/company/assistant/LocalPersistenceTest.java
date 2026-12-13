package com.company.assistant;

import com.company.assistant.application.DocumentIngestionService;
import com.company.assistant.domain.model.AgentPrincipal;
import com.company.assistant.infrastructure.ai.FakeEmbeddingService;
import com.company.assistant.infrastructure.auth.JdbcUserRepository;
import com.company.assistant.infrastructure.auth.JwtService;
import com.company.assistant.infrastructure.extraction.TikaTextExtractionService;
import com.company.assistant.infrastructure.persistence.JdbcConversationRepository;
import com.company.assistant.infrastructure.persistence.JdbcDocumentRepository;
import com.company.assistant.infrastructure.vector.JdbcVectorRepository;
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
    private JdbcVectorRepository vectors;
    private JdbcUserRepository users;
    private JdbcConversationRepository conversations;
    private com.company.assistant.infrastructure.persistence.JdbcSavedProcedureRepository savedRepo;
    private DocumentIngestionService ingestion;

    @BeforeEach
    void setUp() {
        var ds = new DriverManagerDataSource("jdbc:h2:mem:persist_test;DB_CLOSE_DELAY=-1", "sa", "");
        var jdbc = new JdbcTemplate(ds);
        documents = new JdbcDocumentRepository(jdbc);
        vectors = new JdbcVectorRepository(jdbc);
        users = new JdbcUserRepository(jdbc);
        conversations = new JdbcConversationRepository(jdbc);
        savedRepo = new com.company.assistant.infrastructure.persistence.JdbcSavedProcedureRepository(jdbc);
        documents.init();
        vectors.init();
        users.init();
        conversations.init();
        savedRepo.init();
        ingestion = new DocumentIngestionService(new TikaTextExtractionService(),
                new FakeEmbeddingService(), documents, vectors);
    }

    @Test
    void documentsAndVectorsPersistInLocalDb() {
        var doc = ingestion.indexText("Guide de résiliation", "Service Client", "Résiliation",
                "Particulier", "Guide.pdf",
                "Vérifier la date de début du contrat. Vérifier les conditions d'engagement du client.");

        assertTrue(documents.findById(doc.getId()).isPresent());
        var embedding = new FakeEmbeddingService();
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

    @Test
    void jwtRoundTripAndTamperDetection() {
        var jwt = new JwtService();
        ReflectionTestUtils.setField(jwt, "secret", "test-secret-for-unit-test");
        ReflectionTestUtils.setField(jwt, "expirationHours", 8L);
        var agent = new AgentPrincipal("agent@company.local", "Agent Test", "Service Client", "AGENT");

        String token = jwt.issue(agent);
        var parsed = jwt.parse(token);
        assertEquals(agent.email(), parsed.email());
        assertEquals("Service Client", parsed.department());

        var tampered = token.substring(0, token.length() - 2) + "xx";
        assertThrows(IllegalArgumentException.class, () -> jwt.parse(tampered));
        assertEquals(List.of("a"), List.of("a")); // garde-fou : sanity
    }
}
