package com.gitagpt.repository;

import com.gitagpt.entity.Verse;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VerseRepository extends JpaRepository<Verse, Long> {

    List<Verse> findByChapterChapterNumberOrderByVerseNumber(
            Integer chapterNumber
    );

    Optional<Verse> findByChapterChapterNumberAndVerseNumber(
            Integer chapterNumber,
            Integer verseNumber
    );

    long countByChapterChapterNumber(Integer chapterNumber);
}

