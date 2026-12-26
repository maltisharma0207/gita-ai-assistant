package com.gitagpt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class GitaAiBackendApplication {

    public static void main(String[] args) {

        // Set timezone before initializing Spring or PostgreSQL.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        SpringApplication.run(GitaAiBackendApplication.class, args);
    }
}
