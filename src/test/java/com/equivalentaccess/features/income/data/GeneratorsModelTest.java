package com.equivalentaccess.features.income.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.income.domain.Generator;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link GeneratorsModel}. */
class GeneratorsModelTest {
    /** Reads the text as a generators file. */
    private static List<Generator> parse(String json) {
        return GeneratorsModel.fromJson(JsonParser.parseString(json).getAsJsonObject()).toEntity();
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Both fields are optional for pack makers. */
        @Test
        void fromJsonFillsInTheIconAndGrowth() {
            assertEquals(
                    List.of(new Generator("a", "A", "minecraft:gold_ingot", 5, 2, 1.15)),
                    parse(
                            "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                    + "\"incomePerMinute\":2}]}"));
        }

        /** Defaults must not override the pack. */
        @Test
        void fromJsonKeepsAnExplicitIconAndGrowth() {
            assertEquals(
                    List.of(new Generator("a", "A", "minecraft:dirt", 5, 2, 2.0)),
                    parse(
                            "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                    + "\"incomePerMinute\":2,\"icon\":\"minecraft:dirt\","
                                    + "\"costGrowth\":2}]}"));
        }

        /** An empty file defines no generators. */
        @Test
        void fromJsonReadsAMissingListAsEmpty() {
            assertTrue(GeneratorsModel.fromJson(new JsonObject()).toEntity().isEmpty());
        }

        /** One bad record must not take the others with it. */
        @Test
        void fromJsonSkipsOnlyTheGeneratorThatIsWrong() {
            List<Generator> found =
                    parse(
                            "{\"generators\":[{\"id\":\"a\",\"name\":\"A\"},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":-1,\"incomePerMinute\":1},"
                                    + "{\"id\":\"c\",\"name\":\"C\",\"baseCost\":1,\"incomePerMinute\":1},"
                                    + "{\"id\":\"c\",\"name\":\"D\",\"baseCost\":1,\"incomePerMinute\":1}]}");

            assertEquals(List.of("c"), found.stream().map(Generator::id).toList());
        }
    }
}
