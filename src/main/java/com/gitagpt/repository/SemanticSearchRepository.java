
package com.gitagpt.repository;

import com.gitagpt.dto.SemanticSearchResult;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;

@Repository
public class SemanticSearchRepository {

    private final JdbcTemplate jdbcTemplate;

    public SemanticSearchRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<SemanticSearchResult> search(
            float[] queryEmbedding,
            String language,
            int limit
    ) {
        validateInput(queryEmbedding, language, limit);

        String vectorValue = toVectorString(queryEmbedding);

        String sql = """
                SELECT
                    c.chapter_number,
                    v.verse_number,
                    v.sanskrit,
                    v.transliteration,
                    v.english_translation,
                    v.hindi_translation,
                    1 - (ve.embedding <=> CAST(? AS vector)) AS similarity
                FROM verse_embeddings ve
                JOIN verses v ON v.id = ve.verse_id
                JOIN chapters c ON c.id = v.chapter_id
                WHERE ve.language = ?
                ORDER BY ve.embedding <=> CAST(? AS vector)
                LIMIT ?
                """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new SemanticSearchResult(
                        rs.getInt("chapter_number"),
                        rs.getInt("verse_number"),
                        rs.getString("sanskrit"),
                        rs.getString("transliteration"),
                        rs.getString("english_translation"),
                        rs.getString("hindi_translation"),
                        rs.getDouble("similarity")
                ),
                vectorValue,
                language,
                vectorValue,
                limit
        );
    }

    private void validateInput(
            float[] embedding,
            String language,
            int limit
    ) {
        if (embedding == null || embedding.length != 384) {
            throw new IllegalArgumentException(
                    "Query embedding must contain exactly 384 dimensions"
            );
        }

        for (float value : embedding) {
            if (!Float.isFinite(value)) {
                throw new IllegalArgumentException(
                        "Embedding contains an invalid numeric value"
                );
            }
        }

        if (language == null ||
                !List.of("en", "hi", "sa").contains(language)) {
            throw new IllegalArgumentException(
                    "Supported languages are en, hi and sa"
            );
        }

        if (limit < 1 || limit > 20) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 20"
            );
        }
    }

    private String toVectorString(float[] embedding) {
        StringBuilder builder = new StringBuilder("[");

        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) {
                builder.append(",");
            }

            builder.append(
                    String.format(Locale.ROOT, "%.9g", embedding[i])
            );
        }

        return builder.append("]").toString();
    }
}
