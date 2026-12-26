package com.gitagpt.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI gitaOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("GitaGPT API")
                        .description("""
                                Bhagavad Gita AI Assistant API.

                                Access Bhagavad Gita chapters, Sanskrit verses,
                                transliterations, Hindi and English translations,
                                explanations and word meanings.

                                This API provides the foundation for
                                Bhagavad Gita-based AI conversations.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("GitaGPT Development Team")));
    }
}