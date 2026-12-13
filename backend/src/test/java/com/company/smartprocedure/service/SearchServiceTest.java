package com.company.smartprocedure.service;

import com.company.smartprocedure.service.DocumentIndexingService;
import com.company.smartprocedure.service.RagService;
import com.company.smartprocedure.service.LocalEmbeddingService;
import com.company.smartprocedure.service.LocalGenerationService;
import com.company.smartprocedure.service.DocumentExtractionService;
import com.company.smartprocedure.repository.InMemoryDocumentRepository;
import com.company.smartprocedure.repository.InMemoryVectorSearchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SearchServiceTest {

    private SearchService search;

    @BeforeEach
    void setUp() {
        var embedding = new LocalEmbeddingService();
        var documents = new InMemoryDocumentRepository();
        var vectors = new InMemoryVectorSearchRepository();
        var ingestion = new DocumentIndexingService(
                new DocumentExtractionService(), embedding, documents, vectors);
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
        search = new SearchService(new RagService(embedding, vectors, new LocalGenerationService()));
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
