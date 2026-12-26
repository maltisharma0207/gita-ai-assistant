
package com.gitagpt.controller;

import com.gitagpt.service.GitaDataImportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class GitaImportController {

    private final GitaDataImportService importService;

    public GitaImportController(GitaDataImportService importService) {
        this.importService = importService;
    }

    @PostMapping("/import-gita")
    public ResponseEntity<Map<String, String>> importGita() {

        try {
            importService.importGitaData();

            return ResponseEntity.ok(
                    Map.of(
                            "status", "SUCCESS",
                            "message", "Bhagavad Gita data import completed."
                    )
            );

        } catch (IOException exception) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to read Bhagavad Gita dataset.",
                    exception
            );
        }
    }
}
