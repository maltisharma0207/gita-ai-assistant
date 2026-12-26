
package com.gitagpt.service;

import ai.djl.huggingface.tokenizers.Encoding;
import ai.djl.huggingface.tokenizers.HuggingFaceTokenizer;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;

@Component
public class E5Tokenizer {

    private static final int MAX_LENGTH = 512;

    private final HuggingFaceTokenizer tokenizer;

    public E5Tokenizer(
            @Value("${gita.e5.tokenizer-path:models/e5-small/onnx/tokenizer.json}")
            String tokenizerPath
    ) throws IOException {

        Path path = Path.of(tokenizerPath).toAbsolutePath().normalize();

        if (!path.toFile().exists()) {
            throw new IllegalStateException(
                    "Tokenizer file not found: " + path
            );
        }

        this.tokenizer = HuggingFaceTokenizer.builder()
                .optTokenizerPath(path)
                .optAddSpecialTokens(true)
                .optTruncation(true)
                .optMaxLength(MAX_LENGTH)
                .build();
    }

    public TokenizedInput tokenizePassage(String text) {
        return tokenize(text, false);
    }

    public TokenizedInput tokenizeQuery(String text) {
        return tokenize(text, true);
    }

    private TokenizedInput tokenize(String text, boolean query) {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                    "Input text cannot be null or blank"
            );
        }

        String prefixedText = (query ? "query: " : "passage: ") + text;

        Encoding encoding = tokenizer.encode(prefixedText);

        long[] inputIds = encoding.getIds();
        long[] attentionMask = encoding.getAttentionMask();
        long[] tokenTypeIds = encoding.getTypeIds();

        if (inputIds.length != attentionMask.length ||
                inputIds.length != tokenTypeIds.length) {
            throw new IllegalStateException(
                    "Tokenizer returned inconsistent tensor lengths"
            );
        }

        if (inputIds.length > MAX_LENGTH) {
            throw new IllegalStateException(
                    "Token sequence exceeds maximum length: " + inputIds.length
            );
        }

        return new TokenizedInput(
                inputIds,
                attentionMask,
                tokenTypeIds,
                encoding.getTokens()
        );
    }

    @PreDestroy
    public void close() {
        tokenizer.close();
    }

    public record TokenizedInput(
            long[] inputIds,
            long[] attentionMask,
            long[] tokenTypeIds,
            String[] tokens
    ) {
        public int length() {
            return inputIds.length;
        }
    }
}
