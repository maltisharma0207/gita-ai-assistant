
package com.gitagpt.controller;

import ai.onnxruntime.OrtException;
import com.gitagpt.dto.SemanticSearchRequest;
import com.gitagpt.dto.SemanticSearchResponse;
import com.gitagpt.service.SemanticSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Validated
public class SemanticSearchController {

    private final SemanticSearchService searchService;

    @PostMapping
    public SemanticSearchResponse search(
            @Valid @RequestBody SemanticSearchRequest request
    ) throws OrtException {
        return searchService.search(request);
    }
}
