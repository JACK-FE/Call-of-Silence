package com.krito.callofsilence.undead;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class NotebookService {
    private static final String INCOMPLETE_HINT_TEMPLATE = "线索进度 %d/%d，继续聆听亡灵。";
    private static final String CHAPTER_PATH = "/assets/callofsilence/notebook/undead_chapter.json";
    private static final ChapterData CHAPTER = loadChapterData();

    private NotebookService() {}

    public static String renderUndeadHint(UndeadProgress progress) {
        if (!progress.ritualUnlocked()) {
            return String.format(INCOMPLETE_HINT_TEMPLATE, progress.clueCount(), CHAPTER.totalClues());
        }
        return CHAPTER.finalHint();
    }

    private static ChapterData loadChapterData() {
        try (InputStream stream = NotebookService.class.getResourceAsStream(CHAPTER_PATH)) {
            if (stream == null) {
                throw new IllegalStateException("Missing notebook chapter resource: " + CHAPTER_PATH);
            }
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) {
                throw new IllegalStateException("Invalid notebook chapter json: " + CHAPTER_PATH);
            }
            JsonObject object = parsed.getAsJsonObject();
            String finalHint = readFinalHint(object);
            int clueCount = readClueCount(object);
            return new ChapterData(finalHint, clueCount > 0 ? clueCount : 4);
        } catch (IOException e) {
            throw new IllegalStateException("Failed reading notebook chapter: " + CHAPTER_PATH, e);
        }
    }

    private static String readFinalHint(JsonObject object) {
        JsonElement finalHintElement = object.get("final_hint");
        if (finalHintElement == null || !finalHintElement.isJsonPrimitive()) {
            throw new IllegalStateException("Missing final_hint in notebook chapter: " + CHAPTER_PATH);
        }
        return finalHintElement.getAsString();
    }

    private static int readClueCount(JsonObject object) {
        JsonElement cluesElement = object.get("clues");
        if (cluesElement == null || !cluesElement.isJsonArray()) {
            return 4;
        }
        JsonArray clues = cluesElement.getAsJsonArray();
        int count = 0;
        for (JsonElement clue : clues) {
            if (clue != null && clue.isJsonPrimitive()) {
                count++;
            }
        }
        return count;
    }

    private record ChapterData(String finalHint, int totalClues) {}
}
