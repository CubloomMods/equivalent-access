package com.equivalentaccess.features.income.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorBonus;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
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

        /** Bonuses are kept in the order they are reached. */
        @Test
        void fromJsonReadsTheBonuses() {
            assertEquals(
                    List.of(new GeneratorBonus(10, 2), new GeneratorBonus(25, 3)),
                    parse(
                                    "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                            + "\"incomePerMinute\":2,\"bonuses\":[{\"at\":25,\"times\":3},"
                                            + "{\"at\":10,\"times\":2}]}]}")
                            .get(0)
                            .bonuses());
        }

        /** A bonus that could not work drops its generator, with a warning. */
        @Test
        void fromJsonSkipsAGeneratorWithABadBonus() {
            for (String bonuses :
                    List.of(
                            "[{\"at\":0,\"times\":2}]",
                            "[{\"at\":5,\"times\":1}]",
                            "[{\"at\":5}]",
                            "[{\"at\":5,\"times\":2},{\"at\":5,\"times\":3}]",
                            "[7]",
                            "[{\"times\":2}]",
                            "{}")) {
                assertTrue(
                        parse(
                                        "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                                + "\"incomePerMinute\":2,\"bonuses\":"
                                                + bonuses
                                                + "}]}")
                                .isEmpty(),
                        bonuses);
            }
        }

        /** The smallest bonus that does anything, and a list with none, are both fine. */
        @Test
        void fromJsonAcceptsTheSmallestBonusAndAnEmptyList() {
            List<Generator> found =
                    parse(
                            "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"bonuses\":[{\"at\":1,\"times\":2}]},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"bonuses\":[]}]}");

            assertEquals(List.of(new GeneratorBonus(1, 2)), found.get(0).bonuses());
            assertEquals(List.of(), found.get(1).bonuses());
        }

        /** A generator may hold more or less than the pack's default. */
        @Test
        void fromJsonReadsItsOwnCapAndSkipsANegativeOne() {
            List<Generator> found =
                    parse(
                            "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"capMinutes\":0},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"capMinutes\":-1}]}");

            assertEquals(1, found.size());
            assertEquals(Optional.of(0), found.get(0).capMinutes());
        }

        /** A holding may name its own scene, and most name none. */
        @Test
        void fromJsonReadsTheScene() {
            List<Generator> found =
                    parse(
                            "{\"generators\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"scene\":\"equivalent_access:mine\"},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1}]}");

            assertEquals(Optional.of("equivalent_access:mine"), found.get(0).scene());
            assertEquals(Optional.empty(), found.get(1).scene());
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
