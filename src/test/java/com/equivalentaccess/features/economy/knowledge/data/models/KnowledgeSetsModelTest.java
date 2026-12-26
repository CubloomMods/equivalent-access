package com.equivalentaccess.features.economy.knowledge.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link KnowledgeSetsModel}. */
class KnowledgeSetsModelTest {
    /** Reads the text as a knowledge sets file. */
    private static Map<String, List<String>> parse(String json) {
        return KnowledgeSetsModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Items and tags are both kept as written. */
        @Test
        void fromJsonReadsEverySetWithItsEntries() {
            assertEquals(
                    Map.of("a", List.of("minecraft:dirt", "#minecraft:logs")),
                    parse("{\"a\":[\"minecraft:dirt\",\"#minecraft:logs\"]}"));
        }

        /** A wrong shape must not load as an empty set. */
        @Test
        void fromJsonThrowsWhenASetIsNotAList() {
            assertThrows(RuntimeException.class, () -> parse("{\"a\":1}"));
        }
    }
}
