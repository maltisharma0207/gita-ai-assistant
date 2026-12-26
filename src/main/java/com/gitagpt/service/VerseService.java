
package com.gitagpt.service;

import com.gitagpt.dto.VerseResponse;
import com.gitagpt.entity.Verse;
import com.gitagpt.exception.ResourceNotFoundException;
import com.gitagpt.repository.VerseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VerseService {

    private final VerseRepository verseRepository;

    public VerseService(VerseRepository verseRepository) {
        this.verseRepository = verseRepository;
    }

    @Transactional(readOnly = true)
    public VerseResponse getVerse(Integer chapterNumber, Integer verseNumber) {

        Verse verse = verseRepository
                .findByChapterChapterNumberAndVerseNumber(
                        chapterNumber,
                        verseNumber
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Verse not found: " + chapterNumber + "." + verseNumber
                ));

        return new VerseResponse(
                verse.getChapter().getChapterNumber(),
                verse.getVerseNumber(),
                verse.getSanskrit(),
                verse.getTransliteration(),
                verse.getEnglishTranslation(),
                verse.getHindiTranslation(),
                verse.getEnglishExplanation(),
                verse.getHindiExplanation(),
                verse.getEnglishWordMeanings(),
                verse.getHindiWordMeanings(),
                verse.getVideoUrl(),
                verse.getVideoUrlHindi()
        );
    }
}
