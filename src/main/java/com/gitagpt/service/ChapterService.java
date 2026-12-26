
package com.gitagpt.service;

import com.gitagpt.dto.ChapterResponse;
import com.gitagpt.entity.Chapter;
import com.gitagpt.exception.ResourceNotFoundException;
import com.gitagpt.repository.ChapterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChapterService {

    private final ChapterRepository chapterRepository;

    public ChapterService(ChapterRepository chapterRepository) {
        this.chapterRepository = chapterRepository;
    }

    @Transactional(readOnly = true)
    public List<ChapterResponse> getAllChapters() {

        return chapterRepository.findAll()
                .stream()
                .sorted((a, b) ->
                        a.getChapterNumber().compareTo(b.getChapterNumber()))
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ChapterResponse getChapter(Integer chapterNumber) {

        Chapter chapter = chapterRepository
                .findByChapterNumber(chapterNumber)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Chapter not found: " + chapterNumber
                        ));

        return mapToResponse(chapter);
    }

    private ChapterResponse mapToResponse(Chapter chapter) {

        return new ChapterResponse(
                chapter.getChapterNumber(),
                chapter.getNameSanskrit(),
                chapter.getNameEnglish(),
                chapter.getVerseCount()
        );
    }
}
