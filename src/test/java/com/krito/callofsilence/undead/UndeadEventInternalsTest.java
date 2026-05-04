package com.krito.callofsilence.undead;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UndeadEventInternalsTest {
    @Test
    void invalid_json_mapping_fallback_does_not_throw() {
        List<WhisperLine> lines =
                assertDoesNotThrow(() -> UndeadEventInternals.parseWhisperLinesSafely("{broken json"));
        assertTrue(lines.isEmpty());
    }

    @Test
    void whisper_engine_cache_entry_can_be_removed() {
        Map<UUID, WhisperEngine> engines = new HashMap<>();
        UUID playerId = UUID.randomUUID();
        engines.put(playerId, new WhisperEngine(60));

        UndeadEventInternals.removeWhisperEngine(engines, playerId);

        assertEquals(0, engines.size());
    }

    @Test
    void parses_whisper_text_from_resource_json() throws Exception {
        try (InputStream stream =
                UndeadEventInternalsTest.class.getResourceAsStream("/assets/callofsilence/whispers/undead/initial.json")) {
            assertNotNull(stream);
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);

            List<WhisperLine> lines = UndeadEventInternals.parseWhisperLinesSafely(json);

            assertTrue(lines.stream().anyMatch(line ->
                    "ZOMBIE".equals(line.clue()) && "腐朽的脚步在黑暗里回响。".equals(line.text())));
        }
    }
}
