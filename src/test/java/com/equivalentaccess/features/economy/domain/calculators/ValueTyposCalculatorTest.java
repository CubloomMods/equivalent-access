package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValueTyposCalculator}. */
class ValueTyposCalculatorTest {
    /** The problems when only gems exist, mod {@code a} is installed and one tag has items. */
    private static List<String> problems(
            Map<String, Long> items, Map<String, Long> tags, Map<String, Optional<String>> learns) {
        return ValueTyposCalculator.problems(
                new ValueOverridesEntity(items, tags, learns),
                Set.of("a:gem")::contains,
                Set.of("a", "minecraft")::contains,
                "a:gems"::equals);
    }

    /** Cases for {@code problems()}. */
    @Nested
    @DisplayName("Method problems() behaves correctly")
    class Problems {
        /** Good entries are not reported. */
        @Test
        void problemsIsEmptyForKnownIds() {
            assertEquals(
                    List.of(),
                    problems(
                            Map.of("a:gem", 1L),
                            Map.of("a:gems", 1L),
                            Map.of("a:gem", Optional.of("a:gem"))));
        }

        /** A mistyped key or target of an installed mod is named, and so is a missing namespace. */
        @Test
        void problemsNamesUnknownItemsInKeysAndTargets() {
            assertEquals(
                    List.of(
                            "values.json: no item is called a:gme",
                            "values.json: no item is called a:rok",
                            "values.json: no item is called diamnd"),
                    problems(
                            Map.of("diamnd", 1L),
                            Map.of(),
                            Map.of("a:gem", Optional.of("a:rok"), "a:gme", Optional.empty())));
        }

        /** Nothing is said about a mod that is not installed. */
        @Test
        void problemsSkipsModsThatAreNotInstalled() {
            assertEquals(
                    List.of(),
                    problems(
                            Map.of("other:thing", 1L),
                            Map.of("other:things", 1L),
                            Map.of("other:x", Optional.of("other:y"))));
        }

        /** An empty tag of an installed mod or of the shared ones is named. */
        @Test
        void problemsNamesEmptyTags() {
            assertEquals(
                    List.of(
                            "values.json: no item is in the tag #a:gmes",
                            "values.json: no item is in the tag #c:ores"),
                    problems(Map.of(), Map.of("a:gmes", 1L, "c:ores", 1L), Map.of()));
        }

        /** One id written twice is named once, and a target of a missing mod is left alone. */
        @Test
        void problemsNamesAnIdOnceAndSkipsAMissingModsTarget() {
            assertEquals(
                    List.of("values.json: no item is called a:gme"),
                    problems(
                            Map.of("a:gme", 1L),
                            Map.of(),
                            Map.of("a:gme", Optional.of("other:thing"))));
        }

        /** A tag written without a mod counts as the game's. */
        @Test
        void problemsNamesAnEmptyTagWithoutANamespace() {
            assertEquals(
                    List.of("values.json: no item is in the tag #logz"),
                    problems(Map.of(), Map.of("logz", 1L), Map.of()));
        }
    }
}
