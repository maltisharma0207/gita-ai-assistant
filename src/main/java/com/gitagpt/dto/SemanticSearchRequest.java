package com.gitagpt.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SemanticSearchRequest(

        @NotBlank(message = "Query cannot be blank")
        @Size(max = 2000, message = "Query cannot exceed 2000 characters")
        String query,

        @NotBlank(message = "Language is required")
        String language,

        @Min(value = 1, message = "Result limit must be at least 1")
        @Max(value = 20, message = "Result limit cannot exceed 20")
        Integer limit

) {
}