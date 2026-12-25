package com.equivalentaccess.features.income.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.income.domain.Generator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class GeneratorsModelTest {
    private static List<Generator> parse(String json) {
        return GeneratorsModel.fromJson(JsonParser.parseString(json).getAsJsonObject()).toEntity();
    }

    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        @Test
        void fromJsonFillsInTheIconAndGrowth() {
            assertEquals(
                    List.of(new Generator("a", "A", "minecraft:gold_ingot", 5, 2, 1.15)),
                    parse(
                            "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                    + "\"incomePerMinute\":2}]}"));
        }

        @Test
        void fromJsonKeepsAnExplicitIconAndGrowth() {
            assertEquals(
                    List.of(new Generator("a", "A", "minecraft:dirt", 5, 2, 2.0)),
                    parse(
                            "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                    + "\"incomePerMinute\":2,\"icon\":\"minecraft:dirt\","
                                    + "\"costGrowth\":2}]}"));
        }

        @Test
        void fromJsonReadsAMissingListAsEmpty() {
            assertTrue(GeneratorsModel.fromJson(new JsonObject()).toEntity().isEmpty());
        }

        @Test
        void fromJsonThrowsWhenACostIsMissing() {
            assertThrows(
                    RuntimeException.class,
                    () -> parse("{\"generators\":[{\"id\":\"a\",\"name\":\"A\"}]}"));
        }
    }
}
