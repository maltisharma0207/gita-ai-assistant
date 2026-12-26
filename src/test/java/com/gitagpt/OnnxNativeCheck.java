package com.gitagpt;

import ai.onnxruntime.OrtEnvironment;

public class OnnxNativeCheck {

    public static void main(String[] args) {
        try (OrtEnvironment environment = OrtEnvironment.getEnvironment()) {
            System.out.println("ONNX Runtime initialized successfully!");
            System.out.println("Runtime version: " + environment.getVersion());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}