package com.equivalentaccess.features.knowledge.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class KnowledgeSetsModelTest {
    private static Map<String, List<String>> parse(String json) {
        return KnowledgeSetsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonReadsEverySetWithItsEntries() {
            assertEquals(
                    Map.of("a", List.of("minecraft:dirt", "#minecraft:logs")),
                    parse("{\"a\":[\"minecraft:dirt\",\"#minecraft:logs\"]}"));
        }

        @Test
        void fromJsonThrowsWhenASetIsNotAList() {
            assertThrows(RuntimeException.class, () -> parse("{\"a\":1}"));
        }
    }
}
