
package com.gitagpt.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(
        name = "verses",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_chapter_verse",
                        columnNames = {"chapter_id", "verse_number"}
                )
        }
)
@Data
public class Verse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @Column(name = "verse_number", nullable = false)
    private Integer verseNumber;

    @Column(name = "sanskrit", columnDefinition = "TEXT")
    private String sanskrit;

    @Column(name = "transliteration", columnDefinition = "TEXT")
    private String transliteration;

    @Column(name = "english_translation", columnDefinition = "TEXT")
    private String englishTranslation;

    @Column(name = "hindi_translation", columnDefinition = "TEXT")
    private String hindiTranslation;

    @Column(name = "english_explanation", columnDefinition = "TEXT")
    private String englishExplanation;

    @Column(name = "hindi_explanation", columnDefinition = "TEXT")
    private String hindiExplanation;

    @Column(name = "english_word_meanings", columnDefinition = "TEXT")
    private String englishWordMeanings;

    @Column(name = "hindi_word_meanings", columnDefinition = "TEXT")
    private String hindiWordMeanings;

    @Column(name = "video_url", columnDefinition = "TEXT")
    private String videoUrl;

    @Column(name = "video_url_hindi", columnDefinition = "TEXT")
    private String videoUrlHindi;

}
