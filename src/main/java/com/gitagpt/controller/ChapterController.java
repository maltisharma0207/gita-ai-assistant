
package com.gitagpt.controller;

import com.gitagpt.dto.ChapterResponse;
import com.gitagpt.service.ChapterService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/v1/chapters")
@RequiredArgsConstructor
public class ChapterController {

    private final ChapterService chapterService;

    @GetMapping
    public List<ChapterResponse> getAllChapters() {
        return chapterService.getAllChapters();
    }

    @GetMapping("/{chapterNumber}")
    public ChapterResponse getChapter(
            @PathVariable
            @Min(value = 1, message = "Chapter number must be at least 1")
            @Max(value = 18, message = "Chapter number cannot exceed 18")
            Integer chapterNumber) {

        return chapterService.getChapter(chapterNumber);
    }
}
