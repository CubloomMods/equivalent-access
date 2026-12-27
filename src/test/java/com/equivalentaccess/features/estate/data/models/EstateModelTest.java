package com.equivalentaccess.features.estate.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.HoldingTierEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link EstateModel}. */
class EstateModelTest {
    /** Reads the holdings of the text as an estate file. */
    private static List<HoldingEntity> parse(String json) {
        return EstateModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity()
                .holdings();
    }

    /** Reads the settings of the text as an estate file. */
    private static IncomeSettingsEntity settings(String json) {
        return EstateModel.fromJson(JsonParser.parseString(json).getAsJsonObject())
                .toEntity()
                .settings();
    }

    /** An estate file with one holding that has these tiers. */
    private static String holding(String tiers) {
        return "{\"holdings\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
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
                    List.of(new HoldingEntity("a", "A", "minecraft:gold_ingot", 5, 2, 1.15)),
                    parse(
                            "{\"holdings\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                    + "\"incomePerMinute\":2}]}"));
        }

        /** Defaults must not override the pack. */
        @Test
        void fromJsonKeepsAnExplicitIconAndGrowth() {
            assertEquals(
                    List.of(new HoldingEntity("a", "A", "minecraft:dirt", 5, 2, 2.0)),
                    parse(
                            "{\"holdings\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":5,"
                                    + "\"incomePerMinute\":2,\"icon\":\"minecraft:dirt\","
                                    + "\"costGrowth\":2}]}"));
        }

        /** Tiers are kept in the order they are reached, with only what they change. */
        @Test
        void fromJsonReadsTheTiers() {
            assertEquals(
                    List.of(
                            new HoldingTierEntity(10, 25, Optional.of(20), Optional.empty()),
                            new HoldingTierEntity(25, 0, Optional.empty(), Optional.of(1.1))),
                    parse(
                                    holding(
                                            "[{\"at\":25,\"costGrowth\":1.1},"
                                                    + "{\"at\":10,\"percent\":25,\"capMinutes\":20}]"))
                            .get(0)
                            .tiers());
        }

        /** A tier that could not work drops its holding, with a warning. */
        @Test
        void fromJsonSkipsAHoldingWithABadTier() {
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
                assertTrue(parse(holding(tiers)).isEmpty(), tiers);
            }
        }

        /** A holding may hold more or less than the pack's default. */
        @Test
        void fromJsonReadsItsOwnCapAndSkipsANegativeOne() {
            List<HoldingEntity> found =
                    parse(
                            "{\"holdings\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"capMinutes\":0},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"capMinutes\":-1}]}");

            assertEquals(1, found.size());
            assertEquals(Optional.of(0), found.get(0).capMinutes());
        }

        /** A holding may name its own scene, and most name none. */
        @Test
        void fromJsonReadsTheScene() {
            List<HoldingEntity> found =
                    parse(
                            "{\"holdings\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"scene\":\"equivalent_access:mine\"},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1}]}");

            assertEquals(Optional.of("equivalent_access:mine"), found.get(0).scene());
            assertEquals(Optional.empty(), found.get(1).scene());
        }

        /** A limit of none would hide the holding, so it is a mistake. */
        @Test
        void fromJsonReadsTheMaximumAndSkipsOneBelowOne() {
            List<HoldingEntity> found =
                    parse(
                            "{\"holdings\":[{\"id\":\"a\",\"name\":\"A\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"maxOwned\":50},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":1,"
                                    + "\"incomePerMinute\":1,\"maxOwned\":0}]}");

            assertEquals(1, found.size());
            assertEquals(Optional.of(50), found.get(0).maxOwned());
        }

        /** Packs opt in to base income, and holdings fill for two hours. */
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

        /** An empty file defines no holdings. */
        @Test
        void fromJsonReadsAMissingListAsEmpty() {
            assertTrue(EstateModel.fromJson(new JsonObject()).toEntity().holdings().isEmpty());
        }

        /** One bad record must not take the others with it. */
        @Test
        void fromJsonSkipsOnlyTheHoldingThatIsWrong() {
            List<HoldingEntity> found =
                    parse(
                            "{\"holdings\":[{\"id\":\"a\",\"name\":\"A\"},"
                                    + "{\"id\":\"b\",\"name\":\"B\",\"baseCost\":-1,\"incomePerMinute\":1},"
                                    + "{\"id\":\"c\",\"name\":\"C\",\"baseCost\":1,\"incomePerMinute\":1},"
                                    + "{\"id\":\"c\",\"name\":\"D\",\"baseCost\":1,\"incomePerMinute\":1}]}");

            assertEquals(List.of("c"), found.stream().map(HoldingEntity::id).toList());
        }
    }
}
