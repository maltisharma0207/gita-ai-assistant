
package com.gitagpt.dto;

public record ChapterResponse(
        Integer chapterNumber,
        String nameSanskrit,
        String nameEnglish,
        Integer verseCount
) {
}
