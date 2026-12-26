
package com.gitagpt;

import ai.onnxruntime.*;
import org.junit.jupiter.api.Test;

import java.nio.file.Paths;

class OnnxModelInspectorTest {

    @Test
    void inspectModel() throws Exception {
        String modelPath = "models/e5-small/onnx/model.onnx";

        try (OrtEnvironment environment = OrtEnvironment.getEnvironment();
             OrtSession.SessionOptions options = new OrtSession.SessionOptions();
             OrtSession session = environment.createSession(
                     Paths.get(modelPath).toAbsolutePath().toString(), options)) {

            System.out.println("\n========== ONNX MODEL INPUTS ==========");

            session.getInputInfo().forEach((name, nodeInfo) -> {
                TensorInfo tensor = (TensorInfo) nodeInfo.getInfo();

                System.out.println(
                        "Input: " + name +
                                " | Type: " + tensor.type +
                                " | Shape: " + java.util.Arrays.toString(tensor.getShape())
                );
            });

            System.out.println("\n========== ONNX MODEL OUTPUTS ==========");

            session.getOutputInfo().forEach((name, nodeInfo) -> {
                TensorInfo tensor = (TensorInfo) nodeInfo.getInfo();

                System.out.println(
                        "Output: " + name +
                                " | Type: " + tensor.type +
                                " | Shape: " + java.util.Arrays.toString(tensor.getShape())
                );
            });
        }
    }
}
