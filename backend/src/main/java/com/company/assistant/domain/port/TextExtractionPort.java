package com.company.assistant.domain.port;

import java.io.InputStream;

/** Extraction du texte brut d'un fichier (PDF, txt, docx...) via Apache Tika. */
public interface TextExtractionPort {
    String extract(InputStream input, String fileName);
}
