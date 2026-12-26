package com.gitagpt.repository;

import com.gitagpt.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {

    Optional<Chapter> findByChapterNumber(Integer chapterNumber);
}

