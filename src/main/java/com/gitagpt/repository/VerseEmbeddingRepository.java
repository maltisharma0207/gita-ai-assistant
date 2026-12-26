
package com.gitagpt.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Locale;

@Repository
public class VerseEmbeddingRepository {

    private static final int EMBEDDING_DIMENSION = 384;

    private final JdbcTemplate jdbcTemplate;

    public VerseEmbeddingRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void saveEmbedding(
            Long verseId,
            String language,
            float[] embedding,
            String modelName
    ) {

        if (verseId == null) {
            throw new IllegalArgumentException("Verse ID cannot be null");
        }

        validateLanguage(language);

        if (embedding == null || embedding.length != EMBEDDING_DIMENSION) {
            throw new IllegalArgumentException(
                    "Embedding must contain exactly 384 dimensions"
            );
        }

        if (modelName == null || modelName.isBlank()) {
            throw new IllegalArgumentException("Model name cannot be blank");
        }

        String vectorValue = toVectorString(embedding);

        String sql = """
                INSERT INTO verse_embeddings
                    (verse_id, language, embedding, model_name)
                VALUES (?, ?, CAST(? AS vector), ?)
                ON CONFLICT (verse_id, language)
                DO UPDATE SET
                    embedding = EXCLUDED.embedding,
                    model_name = EXCLUDED.model_name,
                    created_at = CURRENT_TIMESTAMP
                """;

        jdbcTemplate.update(
                sql,
                verseId,
                language,
                vectorValue,
                modelName
        );
    }

    public boolean existsByVerseIdAndLanguage(
            Long verseId,
            String language
    ) {

        if (verseId == null) {
            throw new IllegalArgumentException("Verse ID cannot be null");
        }

        validateLanguage(language);

        String sql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM verse_embeddings
                    WHERE verse_id = ?
                    AND language = ?
                )
                """;

        Boolean exists = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                verseId,
                language
        );

        return Boolean.TRUE.equals(exists);
    }

    public long countByLanguage(String language) {

        validateLanguage(language);

        String sql = """
                SELECT COUNT(*)
                FROM verse_embeddings
                WHERE language = ?
                """;

        Long count = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                language
        );

        return count == null ? 0 : count;
    }

    private void validateLanguage(String language) {

        if (!"en".equals(language)
                && !"hi".equals(language)
                && !"sa".equals(language)) {
            throw new IllegalArgumentException(
                    "Unsupported language: " + language
            );
        }
    }

    private String toVectorString(float[] embedding) {

        StringBuilder vector = new StringBuilder("[");

        for (int i = 0; i < embedding.length; i++) {

            float value = embedding[i];

            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Embedding contains a non-finite value"
                );
            }

            if (i > 0) {
                vector.append(",");
            }

            vector.append(String.format(Locale.ROOT, "%.9g", value));
        }

        vector.append("]");

        return vector.toString();
    }
}
