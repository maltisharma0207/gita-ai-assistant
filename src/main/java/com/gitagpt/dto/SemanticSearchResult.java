package com.gitagpt.dto;

public record SemanticSearchResult(
        Integer chapter,
        Integer verse,
        String sanskrit,
        String transliteration,
        String englishTranslation,
        String hindiTranslation,
        Double similarity
) {
}