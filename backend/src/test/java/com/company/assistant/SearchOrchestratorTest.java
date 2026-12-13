package com.company.assistant;

import com.company.assistant.application.DocumentIngestionService;
import com.company.assistant.application.SearchOrchestrator;
import com.company.assistant.infrastructure.ai.FakeEmbeddingService;
import com.company.assistant.infrastructure.ai.FakeLlmService;
import com.company.assistant.infrastructure.extraction.TikaTextExtractionService;
import com.company.assistant.infrastructure.persistence.InMemoryDocumentRepository;
import com.company.assistant.infrastructure.vector.InMemoryVectorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SearchOrchestratorTest {

    private SearchOrchestrator search;

    @BeforeEach
    void setUp() {
        var embedding = new FakeEmbeddingService();
        var documents = new InMemoryDocumentRepository();
        var vectors = new InMemoryVectorRepository();
        var ingestion = new DocumentIngestionService(
                new TikaTextExtractionService(), embedding, documents, vectors);
        ingestion.indexText("Guide de résiliation anticipée", "Service Client", "Résiliation",
                "Particulier", "Guide_Résiliation.pdf",
                "Procédure de résiliation anticipée. Vérifier la date de début du contrat. "
                        + "Vérifier les conditions d'engagement et les frais de résiliation. "
                        + "Envoyer une confirmation écrite au client.");
        ingestion.indexText("Restauration de sauvegarde serveur", "Informatique", "Sauvegarde",
                "Employé", "Procedure_Restauration.pdf",
                "Procédure de restauration d'une sauvegarde serveur. Identifier le serveur concerné par la panne disque. "
                        + "Lancer la restauration depuis la dernière sauvegarde valide. "
                        + "Vérifier l'intégrité des données restaurées puis redémarrer le service.");
        search = new SearchOrchestrator(embedding, vectors, new FakeLlmService());
    }

    @Test
    void returnsGroundedProcedureWithSources() {
        var result = search.search(
                "Un client veut résilier son abonnement avant la fin de son engagement",
                null, null, null);
        assertNull(result.clarificationQuestion());
        assertFalse(result.steps().isEmpty());
        assertEquals("Guide de résiliation anticipée", result.sources().get(0).title());
    }

    @Test
    void findsAnotherProcedureBySituation() {
        var result = search.search("serveur en panne disque, comment restaurer la sauvegarde",
                null, null, null);
        assertNull(result.clarificationQuestion());
        assertEquals("Restauration de sauvegarde serveur", result.sources().get(0).title());
    }

    @Test
    void departmentAclFiltersOutResults() {
        var result = search.search(
                "Un client veut résilier son abonnement avant la fin de son engagement",
                null, null, Set.of("Ressources Humaines"));
        assertNotNull(result.clarificationQuestion());
        assertTrue(result.sources().isEmpty());
    }
}
