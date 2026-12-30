package com.equivalentaccess.shared.config.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link UnknownNamesCalculator}. */
class UnknownNamesCalculatorTest {
    /** An object written as text. */
    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    /** Cases for {@code shape()}. */
    @Nested
    @DisplayName("Method shape() behaves correctly")
    class Shape {
        /** A file is found by its name or by a pattern with the same folders. */
        @Test
        void shapeFindsAFileByNameOrPattern() {
            JsonObject known = json("{\"a.json\":1,\"d/*\":2}");

            assertEquals(
                    Optional.of(known.get("a.json")),
                    UnknownNamesCalculator.shape(known, "a.json"));
            assertEquals(
                    Optional.of(known.get("d/*")), UnknownNamesCalculator.shape(known, "d/x.json"));
            assertEquals(Optional.empty(), UnknownNamesCalculator.shape(known, "b.json"));
            assertEquals(Optional.empty(), UnknownNamesCalculator.shape(known, "d/e/x.json"));
        }
    }

    /** Cases for {@code settings()}. */
    @Nested
    @DisplayName("Method settings() behaves correctly")
    class Settings {
        /** An unknown setting is named where it is, in lists too. */
        @Test
        void settingsNamesWhatTheShapeDoesNotHave() {
            assertEquals(
                    List.of("unknown setting 'x'", "unknown setting 'e[2].y'"),
                    UnknownNamesCalculator.settings(
                            json("{\"e\":[{\"id\":\"\"}]}"),
                            json("{\"x\":1,\"e\":[{\"id\":\"a\"},{\"y\":1}]}")));
        }

        /** Remove, a note, a free name and a value not looked into are all fine. */
        @Test
        void settingsAcceptsWhatTheShapeLeavesOpen() {
            assertEquals(
                    List.of(),
                    UnknownNamesCalculator.settings(
                            json("{\"m\":{\"*\":\"\"},\"v\":\"\",\"e\":[{}]}"),
                            json(
                                    "{\"remove\":true,\"_note\":\"n\",\"m\":{\"any\":1},"
                                            + "\"v\":{\"deep\":1},\"e\":{\"other\":1}}")));
        }
    }
}
