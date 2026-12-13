package com.company.assistant.infrastructure.extraction;

import com.company.assistant.domain.port.TextExtractionPort;
import org.apache.tika.Tika;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Service
public class TikaTextExtractionService implements TextExtractionPort {

    private final Tika tika = new Tika();

    @Override
    public String extract(InputStream input, String fileName) {
        try {
            if (fileName != null && fileName.toLowerCase().endsWith(".txt")) {
                return new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
            return tika.parseToString(input);
        } catch (Exception e) {
            throw new IllegalArgumentException("Extraction du texte impossible pour " + fileName + " : " + e.getMessage(), e);
        }
    }
}
