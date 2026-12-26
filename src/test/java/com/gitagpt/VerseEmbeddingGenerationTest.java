
package com.gitagpt;

import com.gitagpt.repository.VerseEmbeddingRepository;
import com.gitagpt.service.VerseEmbeddingGenerationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class VerseEmbeddingGenerationTest {

    @Autowired
    private VerseEmbeddingGenerationService generationService;

    @Autowired
    private VerseEmbeddingRepository embeddingRepository;

    @Test
    void shouldGenerateEmbeddingsForVerseOne() throws Exception {

        Map<String, String> results =
                generationService.generateForVerse(1L);

        System.out.println("Embedding generation results:");

        results.forEach((language, status) ->
                System.out.println(language + " -> " + status)
        );

        assertEquals(3, results.size());
        assertTrue(results.values().stream()
                .allMatch(status -> status.startsWith("GENERATED")));
    }

    @Test
    void shouldGenerateEmbeddingsForAllVerses() throws Exception {

        Map<String, Object> summary =
                generationService.generateForAllVerses(25);

        System.out.println("\n===== BATCH GENERATION SUMMARY =====");

        summary.forEach((key, value) ->
                System.out.println(key + " = " + value)
        );

        assertEquals(701, summary.get("totalVerses"));
        assertEquals(0L, summary.get("failedVerses"));

        assertEquals(701L, embeddingRepository.countByLanguage("sa"));
        assertEquals(701L, embeddingRepository.countByLanguage("en"));
        assertEquals(701L, embeddingRepository.countByLanguage("hi"));
    }
}
