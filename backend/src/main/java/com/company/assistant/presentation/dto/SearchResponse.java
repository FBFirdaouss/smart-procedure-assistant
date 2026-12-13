package com.company.assistant.presentation.dto;

import com.company.assistant.domain.model.SearchResult;

import java.util.List;

public record SearchResponse(
        String answer,
        List<String> steps,
        List<SearchResult.Source> sources,
        String clarificationQuestion,
        double confidence,
        String conversationId
) {
    public static SearchResponse from(SearchResult r) {
        return new SearchResponse(r.answer(), r.steps(), r.sources(),
                r.clarificationQuestion(), r.confidence(), r.conversationId());
    }
}
