
package com.gitagpt.service;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtException;
import ai.onnxruntime.OrtSession;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

@Service
public class E5EmbeddingService {

    private static final int EMBEDDING_DIMENSION = 384;

    private final OrtEnvironment environment;
    private final OrtSession session;

    public E5EmbeddingService(
            @Value("${gita.e5.model-path:models/e5-small/onnx/model.onnx}")
            String modelPath
    ) throws OrtException {

        Path path = Path.of(modelPath).toAbsolutePath().normalize();

        if (!path.toFile().exists()) {
            throw new IllegalStateException(
                    "ONNX model not found: " + path
            );
        }

        this.environment = OrtEnvironment.getEnvironment();

        OrtSession.SessionOptions options =
                new OrtSession.SessionOptions();

        try {
            this.session = environment.createSession(
                    path.toString(),
                    options
            );
        } finally {
            options.close();
        }
    }

    public float[] generateEmbedding(
            E5Tokenizer.TokenizedInput input
    ) throws OrtException {

        long[][] inputIds = {input.inputIds()};
        long[][] attentionMask = {input.attentionMask()};
        long[][] tokenTypeIds = {input.tokenTypeIds()};

        Map<String, OnnxTensor> tensors = new HashMap<>();

        try (
                OnnxTensor inputIdsTensor =
                        OnnxTensor.createTensor(environment, inputIds);

                OnnxTensor attentionMaskTensor =
                        OnnxTensor.createTensor(environment, attentionMask);

                OnnxTensor tokenTypeIdsTensor =
                        OnnxTensor.createTensor(environment, tokenTypeIds)
        ) {

            tensors.put("input_ids", inputIdsTensor);
            tensors.put("attention_mask", attentionMaskTensor);
            tensors.put("token_type_ids", tokenTypeIdsTensor);

            try (OrtSession.Result result = session.run(tensors)) {

                OnnxTensor outputTensor =
                        (OnnxTensor) result.get("last_hidden_state")
                                .orElseThrow(() ->
                                        new IllegalStateException(
                                                "Model output not found"
                                        )
                                );

                float[][][] hiddenStates =
                        (float[][][]) outputTensor.getValue();

                return meanPoolAndNormalize(
                        hiddenStates[0],
                        input.attentionMask()
                );
            }
        }
    }

    private float[] meanPoolAndNormalize(
            float[][] tokenEmbeddings,
            long[] attentionMask
    ) {

        float[] embedding = new float[EMBEDDING_DIMENSION];
        int validTokens = 0;

        if (tokenEmbeddings.length != attentionMask.length) {
            throw new IllegalArgumentException(
                    "Embedding sequence length does not match attention mask"
            );
        }

        for (int token = 0; token < attentionMask.length; token++) {

            if (attentionMask[token] == 0) {
                continue;
            }

            validTokens++;

            for (int dimension = 0;
                 dimension < EMBEDDING_DIMENSION;
                 dimension++) {

                embedding[dimension] +=
                        tokenEmbeddings[token][dimension];
            }
        }

        if (validTokens == 0) {
            throw new IllegalStateException(
                    "No valid tokens available for pooling"
            );
        }

        for (int dimension = 0;
             dimension < EMBEDDING_DIMENSION;
             dimension++) {

            embedding[dimension] /= validTokens;
        }

        double squaredNorm = 0.0;

        for (float value : embedding) {
            squaredNorm += value * value;
        }

        double norm = Math.sqrt(squaredNorm);

        if (norm == 0.0 || !Double.isFinite(norm)) {
            throw new IllegalStateException(
                    "Invalid embedding norm"
            );
        }

        for (int dimension = 0;
             dimension < EMBEDDING_DIMENSION;
             dimension++) {

            embedding[dimension] /= (float) norm;
        }

        return embedding;
    }

    @PreDestroy
    public void close() throws OrtException {
        session.close();
    }
}
