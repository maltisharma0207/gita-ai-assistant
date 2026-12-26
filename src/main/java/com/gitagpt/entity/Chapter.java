package com.gitagpt.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
        name = "chapters",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_chapter_number",
                        columnNames = "chapter_number"
                )
        }
)
@Data
public class Chapter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chapter_number", nullable = false)
    private Integer chapterNumber;

    @Column(name = "name_sanskrit", length = 255)
    private String nameSanskrit;

    @Column(name = "name_english", length = 255)
    private String nameEnglish;

    @Column(name = "verse_count")
    private Integer verseCount;
}
