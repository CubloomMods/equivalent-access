package com.equivalentaccess.features.value.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.equivalentaccess.shared.money.Copper;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ItemValuesTest {
    private ValueOverrides changes = ValueOverrides.NONE;
    private Map<String, Set<String>> tags = Map.of();
    private long generation;
    private List<Recipe> recipes = List.of();

    private final ItemValues values =
            new ItemValues(
                    new ShippedValues(
                            Map.of("a:log", Copper.of(4), "a:gem", Copper.of(500)),
                            List.of(new Recipe("a:plank", 4, List.of(List.of("a:log")))),
                            Set.of()),
                    () -> changes,
                    new GameItems() {
                        @Override
                        public Set<String> tagged(String tagId) {
                            return tags.getOrDefault(tagId, Set.of());
                        }

                        @Override
                        public List<Recipe> recipes() {
                            return recipes;
                        }

                        @Override
                        public Optional<String> leftBehind(String itemId) {
                            return Optional.empty();
                        }

                        @Override
                        public long generation() {
                            return generation;
                        }
                    });

    @Nested
    @DisplayName("Method all() behaves correctly")
    class All {
        @Test
        void allWithoutChangesReturnsTheDefaults() {
            assertEquals(Copper.of(4), values.all().get("a:log"));
        }

        @Test
        void allReplacesAndAddsItemValues() {
            changes = new ValueOverrides(Map.of("a:gem", 800L, "b:new", 2L), Map.of());

            assertEquals(Copper.of(800), values.all().get("a:gem"));
            assertEquals(Copper.of(2), values.all().get("b:new"));
        }

        @Test
        void allLeavesOutAnItemSetToZero() {
            changes = new ValueOverrides(Map.of("a:gem", 0L), Map.of());

            assertFalse(values.all().containsKey("a:gem"));
        }

        @Test
        void allPrefersAnItemOverItsTag() {
            tags = Map.of("c:logs", Set.of("a:log", "a:other"));
            changes = new ValueOverrides(Map.of("a:log", 9L), Map.of("c:logs", 6L));

            assertEquals(Copper.of(9), values.all().get("a:log"));
            assertEquals(Copper.of(6), values.all().get("a:other"));
        }

        @Test
        void allTakesTheLaterNamedOfTwoTags() {
            tags = Map.of("c:a", Set.of("a:log"), "c:b", Set.of("a:log"));
            changes = new ValueOverrides(Map.of(), Map.of("c:b", 7L, "c:a", 6L));

            assertEquals(Copper.of(7), values.all().get("a:log"));
        }

        @Test
        void allLetsATagAddAndRemoveItems() {
            tags = Map.of("c:new", Set.of("b:new"), "c:gems", Set.of("a:gem"));
            changes = new ValueOverrides(Map.of(), Map.of("c:new", 3L, "c:gems", 0L));

            assertEquals(Copper.of(3), values.all().get("b:new"));
            assertFalse(values.all().containsKey("a:gem"));
        }

        @Test
        void allLetsAnItemSetToZeroBeatItsTag() {
            tags = Map.of("c:logs", Set.of("a:log"));
            changes = new ValueOverrides(Map.of("a:log", 0L), Map.of("c:logs", 6L));

            assertFalse(values.all().containsKey("a:log"));
        }

        @Test
        void allPricesFromShippedAndGameRecipesAndTheChanges() {
            recipes = List.of(new Recipe("a:table", 1, List.of(List.of("a:plank"))));
            changes = new ValueOverrides(Map.of("a:log", 8L), Map.of());

            assertEquals(Copper.of(2), values.all().get("a:plank"));
            assertEquals(Copper.of(2), values.all().get("a:table"));
        }

        @Test
        void allGivesARemovedItemNoValueFromARecipeEither() {
            changes = new ValueOverrides(Map.of("a:plank", 0L), Map.of());

            assertFalse(values.all().containsKey("a:plank"));
        }

        @Test
        void allGivesAVariantItsBasesValue() {
            changes = new ValueOverrides(Map.of("minecraft:book", 12L), Map.of());

            assertEquals(Copper.of(12), values.all().get("minecraft:enchanted_book"));
        }

        @Test
        void allLetsAVariantBeRemovedOrPricedWithoutItsBase() {
            changes =
                    new ValueOverrides(
                            Map.of(
                                    "minecraft:book", 12L,
                                    "minecraft:enchanted_book", 0L,
                                    "minecraft:arrow", 14L,
                                    "minecraft:tipped_arrow", 20L),
                            Map.of());

            assertFalse(values.all().containsKey("minecraft:enchanted_book"));
            assertEquals(Copper.of(12), values.all().get("minecraft:book"));
            assertEquals(Copper.of(20), values.all().get("minecraft:tipped_arrow"));
            assertEquals(Copper.of(14), values.all().get("minecraft:arrow"));
        }

        @Test
        void allLeavesAVariantOfAnUnvaluedBaseUnvalued() {
            assertFalse(values.all().containsKey("minecraft:potion"));
        }

        @Test
        void allIsKeptUntilChangesOrTheGameDo() {
            Map<String, Copper> first = values.all();
            assertSame(first, values.all());

            tags = Map.of("c:logs", Set.of("a:log"));
            changes = new ValueOverrides(Map.of(), Map.of("c:logs", 6L));
            assertEquals(Copper.of(6), values.all().get("a:log"));

            tags = Map.of();
            generation++;
            assertEquals(Copper.of(4), values.all().get("a:log"));
        }
    }
}
