package com.equivalentaccess.features.bestiary.data.models;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link OverrideModel}. */
class OverrideModelTest {
    /** Reads the text as a creature file. */
    private static OverrideModel parse(String json) {
        return OverrideModel.fromJson(JsonParser.parseString(json).getAsJsonObject());
    }

    /** Cases for {@code fromJson()}. */
    @Nested
    @DisplayName("Method fromJson() behaves correctly")
    class FromJson {
        /** A percentage outside its range is refused. */
        @Test
        void fromJsonRefusesAPricePercentOutOfRange() {
            for (String percent : List.of("0", "10001")) {
                OverrideModel model =
                        OverrideModel.fromJson(
                                JsonParser.parseString("{\"pricePercent\": " + percent + "}")
                                        .getAsJsonObject());

                assertEquals(Optional.empty(), model.override().pricePercent(), percent);
                assertEquals(1, model.problems().size(), percent);
            }
        }

        /** Both ways of pricing in one file are reported. */
        @Test
        void fromJsonReportsAPriceAndAPercentTogether() {
            OverrideModel model =
                    OverrideModel.fromJson(
                            JsonParser.parseString("{\"price\": 5, \"pricePercent\": 200}")
                                    .getAsJsonObject());

            assertEquals(1, model.problems().size());
        }

        /** A removal that is not true or false is a wrong value, not a crash. */
        @Test
        void fromJsonWithAMalformedRemovalReportsIt() {
            OverrideModel model =
                    OverrideModel.fromJson(
                            JsonParser.parseString("{\"price\": {\"remove\": null}}")
                                    .getAsJsonObject());

            assertEquals(1, model.problems().size());
        }

        /** Every setting is read. */
        @Test
        void fromJsonReadsEverySetting() {
            var read =
                    parse(
                            "{\"shown\": false, \"sigil\": true, \"price\": 7, \"kills\": 2,"
                                    + " \"boss\": true, \"loot\": \"none\", \"portraitScale\": 0.5,"
                                    + " \"profitPercent\": -10, \"keep\": {\"m:a\": 0.5},"
                                    + " \"codeDrops\": [\"m:b\"], \"trophy\": \"m:c\","
                                    + " \"countedChance\": 0.5}");
            var o = read.override();

            assertEquals(List.of(), read.problems());
            assertEquals(Optional.of(false), o.shown());
            assertEquals(Optional.of(true), o.sigil());
            assertEquals(Optional.of(7L), o.price());
            assertEquals(Optional.of(2), o.kills());
            assertEquals(Optional.of(true), o.boss());
            assertEquals(Optional.of(Enums.LootMode.NONE), o.loot());
            assertEquals(Optional.of(0.5), o.portraitScale());
            assertEquals(Optional.of(-10), o.profitPercent());
            assertEquals(Optional.of(0.5), o.countedChance());
            assertEquals(Map.of("m:a", 0.5), o.keep());
            assertEquals(Optional.of(List.of("m:b")), o.codeDrops());
            assertEquals(Optional.of("m:c"), o.trophy());
        }

        /** A chance outside 0 to 1 is not a chance. */
        @Test
        void fromJsonRefusesAChanceAboveOne() {
            var read = parse("{\"countedChance\": 1.5}");

            assertEquals(Optional.empty(), read.override().countedChance());
            assertEquals(1, read.problems().size());
        }

        /** A fraction is not quietly cut off. */
        @Test
        void fromJsonRefusesAFractionWhereAWholeNumberBelongs() {
            var read = parse("{\"price\": 2.5, \"kills\": 1.5, \"profitPercent\": 0.5}");

            assertEquals(3, read.problems().size());
        }

        /** One mistake costs only that setting, and is reported. */
        @Test
        void fromJsonReportsWrongAndUnknownSettingsAndKeepsTheRest() {
            var read =
                    parse(
                            "{\"price\": 0, \"sigil\": \"yes\", \"keep\": {\"m:a\": 2},"
                                    + " \"prise\": 3, \"kills\": 4}");

            assertEquals(4, read.problems().size());
            assertEquals(Optional.empty(), read.override().price());
            assertEquals(Optional.empty(), read.override().sigil());
            assertEquals(Optional.of(4), read.override().kills());
        }
    }

    /** The example file of the mod. */
    @Nested
    @DisplayName("Class OverrideModel behaves correctly")
    class Example {
        /** The creature example is one the mod reads. */
        @Test
        void fromJsonOfTheExampleFindsNothingWrong() throws IOException {
            String text;
            try (InputStream in =
                    OverrideModel.class.getResourceAsStream(
                            "/equivalent_access/examples/bestiary/creatures/minecraft/blaze.json")) {
                text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            assertEquals(
                    List.of(),
                    OverrideModel.fromJson(JsonParser.parseString(text).getAsJsonObject())
                            .problems());
        }
    }
}
