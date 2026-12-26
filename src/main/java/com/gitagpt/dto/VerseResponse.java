
package com.gitagpt.dto;

public record VerseResponse(
        Integer chapter,
        Integer verse,
        String sanskrit,
        String transliteration,
        String englishTranslation,
        String hindiTranslation,
        String englishExplanation,
        String hindiExplanation,
        String englishWordMeanings,
        String hindiWordMeanings,
        String videoUrl,
        String videoUrlHindi
) {
}
