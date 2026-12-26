package com.gitagpt.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    @GetMapping("/health")
    public Map<String, Object> health() {

        return Map.of(
                "application", "GitaGPT",
                "status", "UP",
                "message", "Bhagavad Gita AI Assistant is running",
                "version", "1.0.0",
                "timestamp", Instant.now().toString()
        );
    }
}
