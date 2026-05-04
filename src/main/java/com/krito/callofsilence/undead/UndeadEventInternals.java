package com.krito.callofsilence.undead;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class UndeadEventInternals {
    private UndeadEventInternals() {}

    static List<WhisperLine> parseWhisperLinesSafely(String json) {
        List<WhisperLine> lines = new ArrayList<>();
        try {
            JsonElement root = JsonParser.parseString(json);
            if (!root.isJsonArray()) {
                return lines;
            }
            JsonArray entries = root.getAsJsonArray();
            for (JsonElement entry : entries) {
                if (!entry.isJsonObject()) {
                    continue;
                }
                JsonObject object = entry.getAsJsonObject();
                JsonElement clue = object.get("clue");
                JsonElement entity = object.get("entity");
                JsonElement condition = object.get("condition");
                JsonElement text = object.get("text");
                if (clue == null || entity == null || condition == null || text == null
                        || !clue.isJsonPrimitive()
                        || !entity.isJsonPrimitive()
                        || !condition.isJsonPrimitive()
                        || !text.isJsonPrimitive()) {
                    continue;
                }
                lines.add(new WhisperLine(
                        clue.getAsString(), entity.getAsString(), condition.getAsString(), text.getAsString()));
            }
            return lines;
        } catch (RuntimeException ignored) {
            return lines;
        }
    }

    static void removeWhisperEngine(Map<UUID, WhisperEngine> engines, UUID playerId) {
        engines.remove(playerId);
    }
}
