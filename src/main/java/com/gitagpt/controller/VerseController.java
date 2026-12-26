
package com.gitagpt.controller;

import com.gitagpt.dto.VerseResponse;
import com.gitagpt.service.VerseService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/api/v1/verses")
@RequiredArgsConstructor
public class VerseController {

    private final VerseService verseService;

    @GetMapping("/{chapterNumber}/{verseNumber}")
    public VerseResponse getVerse(
            @PathVariable
            @Min(value = 1, message = "Chapter number must be at least 1")
            @Max(value = 18, message = "Chapter number cannot exceed 18")
            Integer chapterNumber,

            @PathVariable
            @Min(value = 1, message = "Verse number must be at least 1")
            Integer verseNumber) {

        return verseService.getVerse(chapterNumber, verseNumber);
    }
}
