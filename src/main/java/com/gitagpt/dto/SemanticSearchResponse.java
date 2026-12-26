package com.gitagpt.dto;

import java.util.List;

public record SemanticSearchResponse(
        String query,
        String language,
        int totalResults,
        List<SemanticSearchResult> results
) {
}