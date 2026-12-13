package com.company.assistant.domain.port;

import java.util.List;

/** Transformation texte -> vecteur. */
public interface EmbeddingPort {
    List<Double> embed(String text);
}
