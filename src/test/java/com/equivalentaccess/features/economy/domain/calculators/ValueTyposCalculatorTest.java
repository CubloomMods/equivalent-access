package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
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
                "a:gems"::equals,
                "a:kind"::equals);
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

        /** A component an installed mod does not have is named once; another mod's is left. */
        @Test
        void problemsNamesAnUnreadableComponent() {
            ValueRuleEntity known = rule("a:kind");
            ValueRuleEntity wrong = rule("a:knd");
            ValueRuleEntity away = rule("other:kind");

            assertEquals(
                    List.of("values.json: no data component can be read as a:knd"),
                    ValueTyposCalculator.problems(
                            new ValueOverridesEntity(
                                    Map.of(),
                                    Map.of(),
                                    Map.of(),
                                    true,
                                    Map.of("a:gem", List.of(known, wrong, wrong, away))),
                            "a:gem"::equals,
                            "a"::equals,
                            tag -> true,
                            "a:kind"::equals));
        }

        /** A tag that only holds rules is checked like any other. */
        @Test
        void problemsNamesAnEmptyTagThatOnlyHoldsRules() {
            assertEquals(
                    List.of("values.json: no item is in the tag #a:gmes"),
                    ValueTyposCalculator.problems(
                            new ValueOverridesEntity(
                                    Map.of(),
                                    Map.of(),
                                    Map.of(),
                                    true,
                                    Map.of("#a:gmes", List.of(rule("a:kind")))),
                            id -> true,
                            "a"::equals,
                            tag -> false,
                            "a:kind"::equals));
        }

        /** A table rule over this component. */
        private ValueRuleEntity rule(String component) {
            return new TableRuleEntity(
                    new DataKeyEntity(component, Optional.empty()),
                    Map.of("x", AmountEntity.of(1)));
        }
    }
}
