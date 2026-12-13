package com.company.smartprocedure.service;

import com.company.smartprocedure.service.EmbeddingService;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Profil demo : embedding par hachage de tokens (sac de mots).
 * Permet une recherche sémantique lexicale sans aucun service externe.
 * En prod, remplacé par Gemini text-embedding-004.
 */
public class LocalEmbeddingService implements EmbeddingService {

    private static final int DIM = 384;

    @Override
    public List<Double> embed(String text) {
        double[] v = new double[DIM];
        if (text != null) {
            // Supprime les accents : "résilier" et "resilier" donnent le même token.
            String normalized = Normalizer.normalize(text.toLowerCase(Locale.FRENCH), Normalizer.Form.NFD)
                    .replaceAll("\\p{M}+", "");
            Map<String, Integer> counts = new HashMap<>();
            String previous = null;
            for (String token : normalized.split("[^\\p{L}\\p{N}]+")) {
                if (token.length() < 3) continue;
                counts.merge(token, 1, Integer::sum);
                if (previous != null) counts.merge(previous + "_" + token, 1, Integer::sum);
                previous = token;
                // Trigrammes : "resilier" et "resiliation" partagent res/esi/sil/ili...
                if (token.length() >= 4) {
                    for (int i = 0; i + 3 <= token.length(); i++) {
                        counts.merge("~" + token.substring(i, i + 3), 1, Integer::sum);
                    }
                }
            }
            // TF amorti (1 + ln(n)) : les mots répétés ne dominent plus la similarité.
            for (Map.Entry<String, Integer> e : counts.entrySet()) {
                double weight = 1.0 + Math.log(e.getValue());
                if (e.getKey().contains("_")) weight *= 0.7;
                if (e.getKey().startsWith("~")) weight *= 0.35;
                int h = Math.abs(e.getKey().hashCode());
                v[h % DIM] += weight;
                v[(h / DIM) % DIM] += weight * 0.5;
            }
        }
        List<Double> out = new ArrayList<>(DIM);
        for (double d : v) out.add(d);
        return out;
    }
}
