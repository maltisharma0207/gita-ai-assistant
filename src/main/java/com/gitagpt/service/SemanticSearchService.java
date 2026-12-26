
package com.gitagpt.service;

import ai.onnxruntime.OrtException;
import com.gitagpt.dto.SemanticSearchRequest;
import com.gitagpt.dto.SemanticSearchResponse;
import com.gitagpt.dto.SemanticSearchResult;
import com.gitagpt.repository.SemanticSearchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class SemanticSearchService {

    private static final String MODEL_NAME =
            "intfloat/multilingual-e5-small";

    private final E5Tokenizer tokenizer;
    private final E5EmbeddingService embeddingService;
    private final SemanticSearchRepository searchRepository;

    public SemanticSearchService(
            E5Tokenizer tokenizer,
            E5EmbeddingService embeddingService,
            SemanticSearchRepository searchRepository
    ) {
        this.tokenizer = tokenizer;
        this.embeddingService = embeddingService;
        this.searchRepository = searchRepository;
    }

    @Transactional(readOnly = true)
    public SemanticSearchResponse search(SemanticSearchRequest request) throws OrtException {

        String query = request.query().trim();

        String language = request.language()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (!List.of("en", "hi", "sa").contains(language)) {
            throw new IllegalArgumentException(
                    "Supported languages are en, hi and sa"
            );
        }

        int limit = request.limit() == null ? 5 : request.limit();

        if (limit < 1 || limit > 20) {
            throw new IllegalArgumentException(
                    "Search limit must be between 1 and 20"
            );
        }

        E5Tokenizer.TokenizedInput tokenizedInput =
                tokenizer.tokenizeQuery(query);

        float[] queryEmbedding =
                embeddingService.generateEmbedding(tokenizedInput);

        List<SemanticSearchResult> results =
                searchRepository.search(
                        queryEmbedding,
                        language,
                        limit
                );

        return new SemanticSearchResponse(
                query,
                language,
                results.size(),
                results
        );
    }
}
