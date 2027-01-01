package com.equivalentaccess.features.chronicle.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryTierEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ChronicleModel}. */
class ChronicleModelTest {
    /** Reads the stories of the text as a chronicle file. */
    private static List<StoryEntity> parse(String json) {
        return ChronicleModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity()
                .stories();
    }

    /** Reads the settings of the text as a chronicle file. */
    private static IncomeSettingsEntity settings(String json) {
        return ChronicleModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity()
                .settings();
    }

    /** A chronicle file with one story that has these tiers. */
    private static String story(String tiers) {
        return "{\"stories\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                + "\"incomePerMinute\":2,\"tiers\":"
                + tiers
                + "}]}";
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** Both fields are optional for pack makers. */
        @Test
        void fromJsonFillsInTheIconAndGrowth() {
            assertEquals(
                    List.of(new StoryEntity("a", "A", "minecraft:gold_ingot", 5, 2, 1.15)),
                    parse(
                            "{\"stories\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                    + "\"incomePerMinute\":2}]}"));
        }

        /** Defaults must not override the pack. */
        @Test
        void fromJsonKeepsAnExplicitIconAndGrowth() {
            assertEquals(
                    List.of(new StoryEntity("a", "A", "minecraft:dirt", 5, 2, 2.0)),
                    parse(
                            "{\"stories\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                    + "\"incomePerMinute\":2,\"icon\":\"minecraft:dirt\","
                                    + "\"costGrowth\":2}]}"));
        }

        /** Tiers are kept in the order they are reached, with only what they change. */
        @Test
        void fromJsonReadsTheTiers() {
            assertEquals(
                    List.of(
                            new StoryTierEntity(10, 25, Optional.of(20), Optional.empty()),
                            new StoryTierEntity(25, 0, Optional.empty(), Optional.of(1.1))),
                    parse(
                                    story(
                                            "[{\"at\":25,\"costGrowth\":1.1},"
                                                    + "{\"at\":10,\"percent\":25,\"capMinutes\":20}]"))
                            .get(0)
                            .tiers());
        }

        /** A tier that could not work drops its story, with a warning. */
        @Test
        void fromJsonSkipsAStoryWithABadTier() {
            for (String tiers :
                    List.of(
                            "[{\"at\":0,\"percent\":2}]",
                            "[{\"at\":5}]",
                            "[{\"percent\":2}]",
                            "[{\"at\":5,\"percent\":-1}]",
                            "[{\"at\":5,\"capMinutes\":0}]",
                            "[{\"at\":5,\"costGrowth\":0}]",
                            "[{\"at\":5,\"percent\":2},{\"at\":5,\"percent\":3}]",
                            "[7]",
                            "{}")) {
                assertTrue(parse(story(tiers)).isEmpty(), tiers);
            }
        }

        /** A story may hold more or less than the pack's default. */
        @Test
        void fromJsonReadsItsOwnCapAndSkipsANegativeOne() {
            List<StoryEntity> found =
                    parse(
                            "{\"stories\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"capMinutes\":0},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"capMinutes\":-1}]}");

            assertEquals(1, found.size());
            assertEquals(Optional.of(0), found.get(0).capMinutes());
        }

        /** A story may name its own scene, and most name none. */
        @Test
        void fromJsonReadsTheScene() {
            List<StoryEntity> found =
                    parse(
                            "{\"stories\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"scene\":\"equivalent_access:mine\"},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1}]}");

            assertEquals(Optional.of("equivalent_access:mine"), found.get(0).scene());
            assertEquals(Optional.empty(), found.get(1).scene());
        }

        /** A limit of none would hide the story, so it is a mistake. */
        @Test
        void fromJsonReadsTheMaximumAndSkipsOneBelowOne() {
            List<StoryEntity> found =
                    parse(
                            "{\"stories\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"maxOwned\":50},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"maxOwned\":0}]}");

            assertEquals(1, found.size());
            assertEquals(Optional.of(50), found.get(0).maxOwned());
        }

        /** Packs opt in to base income, and stories fill for two hours. */
        @Test
        void fromJsonDefaultsToNoBaseIncomeAndTwoHours() {
            assertEquals(new IncomeSettingsEntity(0, 120), settings("{}"));
        }

        /** A pack sets both, and a cap of 0 or less removes it. */
        @Test
        void fromJsonReadsTheSettingsAndClampsThemAtZero() {
            assertEquals(
                    new IncomeSettingsEntity(7, 30),
                    settings("{\"baseIncome\":7,\"capMinutes\":30}"));
            assertEquals(
                    new IncomeSettingsEntity(0, 0),
                    settings("{\"baseIncome\":-4,\"capMinutes\":-5}"));
        }

        /** The buying and hover numbers are the pack's, within bounds. */
        @Test
        void fromJsonReadsAndBoundsTheBuyingNumbers() {
            assertEquals(
                    new IncomeSettingsEntity(0, 120, 25, 500, 3),
                    settings("{\"bulkAmount\":25,\"mostPerPurchase\":500,\"listedInHover\":3}"));
            assertEquals(
                    new IncomeSettingsEntity(0, 120, 1, 1, 0),
                    settings("{\"bulkAmount\":50,\"mostPerPurchase\":-2,\"listedInHover\":-1}"));
            assertEquals(
                    new IncomeSettingsEntity(0, 120, 10, 10_000, 20),
                    settings("{\"mostPerPurchase\":999999,\"listedInHover\":99}"));
        }

        /** An empty file defines no stories. */
        @Test
        void fromJsonReadsAMissingListAsEmpty() {
            assertTrue(ChronicleModel.fromJson(new JsonObject()).toEntity().stories().isEmpty());
        }

        /** One bad record must not take the others with it. */
        @Test
        void fromJsonSkipsOnlyTheStoryThatIsWrong() {
            List<StoryEntity> found =
                    parse(
                            "{\"stories\":[{\"id\":\"a\",\"name\":\"A\"},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":-1,\"incomePerMinute\":1},"
                                    + "{\"id\":\"c\",\"name\":\"C\",\"baseCost\":1,\"incomePerMinute\":1},"
                                    + "{\"id\":\"c\",\"name\":\"D\",\"baseCost\":1,\"incomePerMinute\":1}]}");

            assertEquals(List.of("c"), found.stream().map(StoryEntity::id).toList());
        }
    }
}
