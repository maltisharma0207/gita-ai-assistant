
package com.gitagpt.service;

import ai.onnxruntime.OrtException;
import com.gitagpt.entity.Verse;
import com.gitagpt.repository.VerseEmbeddingRepository;
import com.gitagpt.repository.VerseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class VerseEmbeddingGenerationService {

    private static final String MODEL_NAME =
            "intfloat/multilingual-e5-small";

    private final VerseRepository verseRepository;
    private final VerseEmbeddingRepository embeddingRepository;
    private final E5Tokenizer tokenizer;
    private final E5EmbeddingService embeddingService;

    public VerseEmbeddingGenerationService(
            VerseRepository verseRepository,
            VerseEmbeddingRepository embeddingRepository,
            E5Tokenizer tokenizer,
            E5EmbeddingService embeddingService
    ) {
        this.verseRepository = verseRepository;
        this.embeddingRepository = embeddingRepository;
        this.tokenizer = tokenizer;
        this.embeddingService = embeddingService;
    }

    @Transactional
    public Map<String, String> generateForVerse(Long verseId)
            throws OrtException {

        Verse verse = verseRepository.findById(verseId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Verse not found: " + verseId
                        )
                );

        Map<String, String> results = new LinkedHashMap<>();

        generateAndSave(
                verseId, "sa", verse.getSanskrit(), results
        );

        generateAndSave(
                verseId, "en", verse.getEnglishTranslation(), results
        );

        generateAndSave(
                verseId, "hi", verse.getHindiTranslation(), results
        );

        return results;
    }

    public Map<String, Object> generateForAllVerses(int pageSize)
            throws OrtException {

        if (pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        long generated = 0;
        long skipped = 0;
        long failed = 0;
        int processedVerses = 0;

        int pageNumber = 0;

        Page<Verse> page;

        do {
            page = verseRepository.findAll(
                    PageRequest.of(
                            pageNumber,
                            pageSize,
                            Sort.by(Sort.Direction.ASC, "id")
                    )
            );

            for (Verse verse : page.getContent()) {

                processedVerses++;

                Map<String, String> results = new LinkedHashMap<>();

                try {
                    generateIfMissing(
                            verse.getId(),
                            "sa",
                            verse.getSanskrit(),
                            results
                    );

                    generateIfMissing(
                            verse.getId(),
                            "en",
                            verse.getEnglishTranslation(),
                            results
                    );

                    generateIfMissing(
                            verse.getId(),
                            "hi",
                            verse.getHindiTranslation(),
                            results
                    );

                    for (String status : results.values()) {
                        if (status.startsWith("GENERATED")) {
                            generated++;
                        } else {
                            skipped++;
                        }
                    }

                } catch (Exception exception) {
                    failed++;

                    System.err.println(
                            "Embedding failed for verse ID "
                                    + verse.getId()
                                    + ": "
                                    + exception.getMessage()
                    );
                }
            }

            pageNumber++;

            System.out.println(
                    "Embedding progress: "
                            + processedVerses
                            + "/"
                            + page.getTotalElements()
                            + " verses | Generated: "
                            + generated
                            + " | Skipped: "
                            + skipped
                            + " | Failed: "
                            + failed
            );

        } while (page.hasNext());

        Map<String, Object> summary = new LinkedHashMap<>();

        summary.put("totalVerses", processedVerses);
        summary.put("generatedEmbeddings", generated);
        summary.put("skippedEmbeddings", skipped);
        summary.put("failedVerses", failed);

        return summary;
    }

    private void generateIfMissing(
            Long verseId,
            String language,
            String text,
            Map<String, String> results
    ) throws OrtException {

        if (embeddingRepository.existsByVerseIdAndLanguage(
                verseId, language
        )) {
            results.put(language, "SKIPPED: Already exists");
            return;
        }

        generateAndSave(verseId, language, text, results);
    }

    private void generateAndSave(
            Long verseId,
            String language,
            String text,
            Map<String, String> results
    ) throws OrtException {

        if (text == null || text.isBlank()) {
            results.put(language, "SKIPPED: Empty text");
            return;
        }

        E5Tokenizer.TokenizedInput input =
                tokenizer.tokenizePassage(text);

        float[] embedding =
                embeddingService.generateEmbedding(input);

        embeddingRepository.saveEmbedding(
                verseId,
                language,
                embedding,
                MODEL_NAME
        );

        results.put(language, "GENERATED: 384 dimensions");
    }
}
