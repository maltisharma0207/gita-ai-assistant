package com.gitagpt;

import com.gitagpt.service.E5EmbeddingService;
import com.gitagpt.service.E5Tokenizer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class E5EmbeddingServiceTest {

    @Test
    void shouldGenerateValidEmbedding() throws Exception {

        E5Tokenizer tokenizer = new E5Tokenizer(
                "models/e5-small/onnx/tokenizer.json"
        );

        E5EmbeddingService embeddingService = new E5EmbeddingService(
                "models/e5-small/onnx/model.onnx"
        );

        try {
            var input = tokenizer.tokenizePassage(
                    "Lord Krishna explains the importance of Dharma and Karma."
            );

            float[] embedding =
                    embeddingService.generateEmbedding(input);

            assertNotNull(embedding);
            assertEquals(384, embedding.length);

            double norm = 0.0;

            for (float value : embedding) {
                assertTrue(Float.isFinite(value));
                norm += value * value;
            }

            assertEquals(1.0, Math.sqrt(norm), 0.0001);

            System.out.println("Embedding dimensions: " + embedding.length);
            System.out.println("Embedding norm: " + Math.sqrt(norm));
            System.out.println("First 10 values:");

            for (int i = 0; i < 10; i++) {
                System.out.print(embedding[i] + " ");
            }

            System.out.println();

        } finally {
            embeddingService.close();
            tokenizer.close();
        }
    }
}