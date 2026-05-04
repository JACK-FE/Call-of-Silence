package com.krito.callofsilence;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class LocalizationCoverageTest {
    @Test
    void zh_cn_should_cover_all_en_us_keys() throws Exception {
        JsonObject enUs = readLang("/assets/callofsilence/lang/en_us.json");
        JsonObject zhCn = readLang("/assets/callofsilence/lang/zh_cn.json");

        Set<String> missing = new HashSet<>();
        for (String key : enUs.keySet()) {
            if (!zhCn.has(key)) {
                missing.add(key);
            }
        }

        assertFalse(missing.size() > 0, "zh_cn missing keys: " + missing);
    }

    private static JsonObject readLang(String path) throws Exception {
        try (InputStream stream = LocalizationCoverageTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, "Missing language file: " + path);
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            return JsonParser.parseString(json).getAsJsonObject();
        }
    }
}
