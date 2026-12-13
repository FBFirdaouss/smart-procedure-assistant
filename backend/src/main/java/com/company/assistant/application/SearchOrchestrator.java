package com.company.assistant.application;

import com.company.assistant.domain.model.SearchResult;
import com.company.assistant.domain.port.EmbeddingPort;
import com.company.assistant.domain.port.LlmPort;
import com.company.assistant.domain.repository.ConversationRepository;
import com.company.assistant.domain.repository.VectorSearchRepository;
import com.company.assistant.domain.repository.VectorSearchRepository.ScoredPassage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Flux complet (étapes 1 à 6) :
 * 1. question de l'agent, 2. compréhension (embedding + contexte),
 * 3. recherche vectorielle, 4. filtrage (département, catégorie, client, droits),
 * 5. génération ancrée sur les passages, 6. réponse avec étapes et sources.
 * Règle : jamais de réponse sans passage pertinent ; toujours des sources citées.
 */
@Service
public class SearchOrchestrator {

    private static final int TOP_K = 5;
    /** En dessous de ce score, on demande une précision plutôt que d'inventer.
     *  Moteur lexical local : scores bas (~0,1-0,6). Embeddings sémantiques Gemini :
     *  pertinents mesurés ~0,82-0,86, hors-sujet ~0,54-0,56 -> seuil 0,70. */
    private static final double MIN_SCORE_LEXICAL = 0.08;
    private static final double MIN_SCORE_SEMANTIC = 0.70;

    private final EmbeddingPort embedding;
    private final VectorSearchRepository vectorStore;
    private final LlmPort llm;
    private final ConversationRepository conversations; // nullable en test unitaire

    @Autowired
    public SearchOrchestrator(EmbeddingPort embedding, VectorSearchRepository vectorStore, LlmPort llm,
                              org.springframework.beans.factory.ObjectProvider<ConversationRepository> conversations) {
        this.embedding = embedding;
        this.vectorStore = vectorStore;
        this.llm = llm;
        this.conversations = conversations.getIfAvailable();
    }

    public SearchOrchestrator(EmbeddingPort embedding, VectorSearchRepository vectorStore, LlmPort llm) {
        this.embedding = embedding;
        this.vectorStore = vectorStore;
        this.llm = llm;
        this.conversations = null;
    }

    public SearchResult search(String situation, String department, String clientType,
                               Set<String> allowedDepartments) {
        return search(situation, null, department, null, clientType, allowedDepartments, null, null);
    }

    public SearchResult search(String situation, String userText, String department, String clientType,
                               Set<String> allowedDepartments, String conversationId, String agentEmail) {
        return search(situation, userText, department, null, clientType, allowedDepartments, conversationId, agentEmail);
    }

    public SearchResult search(String situation, String userText, String department, String category, String clientType,
                               Set<String> allowedDepartments, String conversationId, String agentEmail) {
        if (situation == null || situation.isBlank()) {
            throw new IllegalArgumentException("La description de la situation est obligatoire.");
        }
        String convId = conversationId;
        if (conversations != null) {
            if (convId == null || convId.isBlank()) {
                convId = conversations.createConversation(agentEmail);
            }
            conversations.addMessage(convId, "agent", userText == null || userText.isBlank() ? situation : userText);
        }

        // Étapes 2-4 : embedding de la question + recherche vectorielle filtrée.
        List<Double> queryEmbedding = embedding.embed(situation);
        double minScore = queryEmbedding.size() > 384 ? MIN_SCORE_SEMANTIC : MIN_SCORE_LEXICAL;
        List<ScoredPassage> hits = vectorStore.search(
                queryEmbedding, department, category, clientType, allowedDepartments, TOP_K);

        SearchResult result;
        if (hits.isEmpty() || hits.get(0).score() < minScore) {
            result = SearchResult.clarification(
                    "Je ne trouve pas de procédure correspondant à cette description. "
                            + "Pouvez-vous préciser le type de situation, le département concerné "
                            + "et le profil du client ?", hits.isEmpty() ? 0.0 : hits.get(0).score(), convId);
        } else {
            // Étape 5 : génération ancrée sur les passages retrouvés.
            StringBuilder context = new StringBuilder();
            List<SearchResult.Source> sources = new ArrayList<>();
            for (ScoredPassage hit : hits) {
                var p = hit.passage();
                context.append("--- Source : ").append(p.documentTitle())
                        .append(" (segment ").append(p.chunkIndex()).append(")\n")
                        .append(p.text()).append("\n\n");
                sources.add(new SearchResult.Source(p.documentId(), p.documentTitle(),
                        p.chunkIndex(), excerpt(p.text()), hit.score()));
            }

            String system = """
                    Tu es un assistant de recherche de procédures internes.
                    Réponds UNIQUEMENT à partir des passages fournis. N'invente aucune étape.
                    Structure la réponse : titre de la procédure, puis étapes numérotées,
                    puis conditions ou exceptions mentionnées dans les passages.
                    Cite la source de chaque étape.""";

            String answer = llm.generate(system, "Situation de l'agent :\n" + situation
                    + "\n\nPassages documentaires :\n" + context);
            result = new SearchResult(answer, extractSteps(answer), sources, null, hits.get(0).score(), convId);
        }

        if (conversations != null && convId != null) {
            conversations.addMessage(convId, "assistant",
                    result.clarificationQuestion() != null ? result.clarificationQuestion() : result.answer());
        }
        return result;
    }

    private static List<String> extractSteps(String answer) {
        if (answer == null) return List.of();
        List<String> steps = new ArrayList<>();
        for (String line : answer.split("\\R")) {
            String t = line.trim().replaceFirst("^\\d+[.)]\\s*", "").replaceFirst("^-\\s*", "");
            if (t.endsWith(":")) continue; // en-tête de réponse, pas une étape
            if (t.length() > 15 && Character.isUpperCase(t.charAt(0))) steps.add(t);
        }
        return steps;
    }

    private static String excerpt(String text) {
        String t = text.replaceAll("\\s+", " ").trim();
        return t.length() > 220 ? t.substring(0, 220) + "…" : t;
    }
}
