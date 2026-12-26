
package com.gitagpt.service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import com.gitagpt.entity.Chapter;
import com.gitagpt.entity.Verse;
import com.gitagpt.repository.ChapterRepository;
import com.gitagpt.repository.VerseRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class GitaDataImportService {

    private final ObjectMapper objectMapper;
    private final ChapterRepository chapterRepository;
    private final VerseRepository verseRepository;

    public GitaDataImportService(
            ObjectMapper objectMapper,
            ChapterRepository chapterRepository,
            VerseRepository verseRepository) {
        this.objectMapper = objectMapper;
        this.chapterRepository = chapterRepository;
        this.verseRepository = verseRepository;
    }

    @Transactional
    public void importGitaData() throws IOException {

        System.out.println("Starting Bhagavad Gita data import...");

        JsonNode baseData = readJson("data/base.json");
        JsonNode englishData = readJson("data/en.json");
        JsonNode hindiData = readJson("data/hi.json");

        validateDatasets(baseData, englishData, hindiData);

        Map<Integer, Chapter> chapters = new HashMap<>();

        for (Chapter chapter : chapterRepository.findAll()) {
            chapters.put(chapter.getChapterNumber(), chapter);
        }

        Map<String, Verse> existingVerses = new HashMap<>();

        for (Verse verse : verseRepository.findAll()) {
            String key = verse.getChapter().getChapterNumber()
                    + "-" + verse.getVerseNumber();

            existingVerses.put(key, verse);
        }

        int insertedChapters = 0;
        int insertedVerses = 0;
        int updatedVerses = 0;

        Set<Integer> processedChapters = new HashSet<>();

        for (var record : baseData.properties()) {

            String verseKey = record.getKey();

            JsonNode base = record.getValue();
            JsonNode english = englishData.get(verseKey);
            JsonNode hindi = hindiData.get(verseKey);

            int chapterNumber = base.path("chapter").asInt();
            int verseNumber = base.path("verse").asInt();

            Chapter chapter = chapters.get(chapterNumber);

            if (chapter == null) {
                chapter = new Chapter();
                chapter.setChapterNumber(chapterNumber);
                chapters.put(chapterNumber, chapter);
                insertedChapters++;
            }

            chapter.setNameSanskrit(
                    base.path("chapterName").asText(null)
            );

            chapter.setNameEnglish(
                    base.path("chapterNameTranslation").asText(null)
            );

            chapter.setVerseCount(
                    base.path("chapterVerseCount").asInt()
            );

            processedChapters.add(chapterNumber);

            Verse verse = existingVerses.get(verseKey);

            if (verse == null) {
                verse = new Verse();
                insertedVerses++;
            } else {
                updatedVerses++;
            }

            verse.setChapter(chapter);
            verse.setVerseNumber(verseNumber);

            verse.setSanskrit(
                    base.path("sanskrit").asText(null)
            );

            verse.setTransliteration(
                    base.path("transliteration").asText(null)
            );

            verse.setVideoUrl(
                    base.path("videoUrl").asText(null)
            );

            verse.setVideoUrlHindi(
                    base.path("videoUrlHindi").asText(null)
            );

            verse.setEnglishTranslation(
                    english.path("translation").asText(null)
            );

            verse.setHindiTranslation(
                    hindi.path("translation").asText(null)
            );

            verse.setEnglishExplanation(
                    english.path("explanation").asText(null)
            );

            verse.setHindiExplanation(
                    hindi.path("explanation").asText(null)
            );

            verse.setEnglishWordMeanings(
                    english.path("wordMeanings").asText(null)
            );

            verse.setHindiWordMeanings(
                    hindi.path("wordMeanings").asText(null)
            );

            existingVerses.put(verseKey, verse);
        }

        if (processedChapters.size() != 18) {
            throw new IllegalStateException(
                    "Expected 18 chapters, found "
                            + processedChapters.size()
            );
        }

        chapterRepository.saveAll(chapters.values());
        verseRepository.saveAll(existingVerses.values());

        System.out.println("========== GITA IMPORT SUMMARY ==========");
        System.out.println("Chapters processed: " + processedChapters.size());
        System.out.println("New chapters: " + insertedChapters);
        System.out.println("New verses: " + insertedVerses);
        System.out.println("Updated verses: " + updatedVerses);
        System.out.println("Total verses: " + existingVerses.size());
        System.out.println("==========================================");
    }

    private JsonNode readJson(String fileName) throws IOException {

        ClassPathResource resource = new ClassPathResource(fileName);

        return objectMapper.readTree(resource.getInputStream());
    }

    private void validateDatasets(
            JsonNode base,
            JsonNode english,
            JsonNode hindi) {

        if (!base.isObject()
                || !english.isObject()
                || !hindi.isObject()) {
            throw new IllegalStateException(
                    "All three JSON files must contain JSON objects."
            );
        }

        if (base.size() != english.size()
                || base.size() != hindi.size()) {
            throw new IllegalStateException(
                    "Dataset record counts do not match."
            );
        }

        for (var record : base.properties()) {

            String key = record.getKey();
            JsonNode englishRecord = english.get(key);
            JsonNode hindiRecord = hindi.get(key);

            if (englishRecord == null || hindiRecord == null) {
                throw new IllegalStateException(
                        "Missing translation for verse: " + key
                );
            }

            if (record.getValue().path("chapter").asInt() <= 0
                    || record.getValue().path("verse").asInt() <= 0) {
                throw new IllegalStateException(
                        "Invalid chapter or verse number: " + key
                );
            }
        }

        System.out.println(
                "Dataset validation successful. Records: " + base.size()
        );
    }
}
