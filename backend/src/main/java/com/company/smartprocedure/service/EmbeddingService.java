package com.company.smartprocedure.service;

import java.util.List;

/** Transformation texte -> vecteur. */
public interface EmbeddingService {
    List<Double> embed(String text);
}
