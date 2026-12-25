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
    private List<Recipe> recipes = List.of(new Recipe("a:plank", 4, List.of(List.of("a:log"))));

    private final ItemValues values =
            new ItemValues(
                    new ShippedValues(
                            Map.of("a:log", Copper.of(4), "a:gem", Copper.of(500)),
                            Map.of("a:wet", "a:gem"),
                            Map.of("a:fancy", "a:gem")),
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

    private static ValueOverrides changed(Map<String, Long> items, Map<String, Long> tags) {
        return new ValueOverrides(items, tags, Map.of());
    }

    @Nested
    @DisplayName("Method all() behaves correctly")
    class All {
        @Test
        void allWithoutChangesReturnsTheDefaults() {
            assertEquals(Copper.of(4), values.all().get("a:log"));
        }

        @Test
        void allReplacesAndAddsItemValues() {
            changes = changed(Map.of("a:gem", 800L, "b:new", 2L), Map.of());

            assertEquals(Copper.of(800), values.all().get("a:gem"));
            assertEquals(Copper.of(2), values.all().get("b:new"));
        }

        @Test
        void allLeavesOutAnItemSetToZero() {
            changes = changed(Map.of("a:gem", 0L), Map.of());

            assertFalse(values.all().containsKey("a:gem"));
        }

        @Test
        void allPrefersAnItemOverItsTag() {
            tags = Map.of("c:logs", Set.of("a:log", "a:other"));
            changes = changed(Map.of("a:log", 9L), Map.of("c:logs", 6L));

            assertEquals(Copper.of(9), values.all().get("a:log"));
            assertEquals(Copper.of(6), values.all().get("a:other"));
        }

        @Test
        void allTakesTheLaterNamedOfTwoTags() {
            tags = Map.of("c:a", Set.of("a:log"), "c:b", Set.of("a:log"));
            changes = changed(Map.of(), Map.of("c:b", 7L, "c:a", 6L));

            assertEquals(Copper.of(7), values.all().get("a:log"));
        }

        @Test
        void allLetsATagAddAndRemoveItems() {
            tags = Map.of("c:new", Set.of("b:new"), "c:gems", Set.of("a:gem"));
            changes = changed(Map.of(), Map.of("c:new", 3L, "c:gems", 0L));

            assertEquals(Copper.of(3), values.all().get("b:new"));
            assertFalse(values.all().containsKey("a:gem"));
        }

        @Test
        void allLetsAnItemSetToZeroBeatItsTag() {
            tags = Map.of("c:logs", Set.of("a:log"));
            changes = changed(Map.of("a:log", 0L), Map.of("c:logs", 6L));

            assertFalse(values.all().containsKey("a:log"));
        }

        @Test
        void allPricesFromGameRecipesAndTheChanges() {
            recipes =
                    List.of(
                            new Recipe("a:plank", 4, List.of(List.of("a:log"))),
                            new Recipe("a:table", 1, List.of(List.of("a:plank"))));
            changes = changed(Map.of("a:log", 8L), Map.of());

            assertEquals(Copper.of(2), values.all().get("a:plank"));
            assertEquals(Copper.of(2), values.all().get("a:table"));
        }

        @Test
        void allGivesARemovedItemNoValueFromARecipeEither() {
            changes = changed(Map.of("a:plank", 0L), Map.of());

            assertFalse(values.all().containsKey("a:plank"));
        }

        @Test
        void allLetsAFollowingItemFollowUntilItIsPriced() {
            changes = changed(Map.of("a:gem", 7L), Map.of());
            assertEquals(Copper.of(7), values.all().get("a:wet"));

            changes = changed(Map.of("a:gem", 7L, "a:wet", 9L), Map.of());
            assertEquals(Copper.of(9), values.all().get("a:wet"));
        }

        @Test
        void allLetsWhatSellsAsAnotherItemBeRemovedOrPricedByItself() {
            assertEquals(Copper.of(500), values.all().get("a:fancy"));

            changes = changed(Map.of("a:fancy", 0L), Map.of());
            assertFalse(values.all().containsKey("a:fancy"));
            assertEquals(Copper.of(500), values.all().get("a:gem"));

            changes = changed(Map.of("a:fancy", 900L), Map.of());
            assertEquals(Copper.of(900), values.all().get("a:fancy"));
            assertEquals("a:gem", values.sellsAs().get("a:fancy"));
        }

        @Test
        void allIsKeptUntilChangesOrTheGameDo() {
            Map<String, Copper> first = values.all();
            assertSame(first, values.all());

            tags = Map.of("c:logs", Set.of("a:log"));
            changes = changed(Map.of(), Map.of("c:logs", 6L));
            assertEquals(Copper.of(6), values.all().get("a:log"));

            tags = Map.of();
            generation++;
            assertEquals(Copper.of(4), values.all().get("a:log"));
        }
    }

    @Nested
    @DisplayName("Method sellsAs() behaves correctly")
    class SellsAs {
        @Test
        void sellsAsLetsThePackSendAnItemElsewhereAndFollowsChains() {
            changes =
                    new ValueOverrides(
                            Map.of(), Map.of(), Map.of("a:fancy", "a:log", "a:new", "a:fancy"));

            assertEquals(Map.of("a:fancy", "a:log", "a:new", "a:log"), values.sellsAs());
            assertEquals(Copper.of(4), values.all().get("a:new"));
        }

        @Test
        void sellsAsOfAnItemBeatsThePriceOfItsTag() {
            tags = Map.of("c:t", Set.of("a:new"));
            changes = new ValueOverrides(Map.of(), Map.of("c:t", 99L), Map.of("a:new", "a:log"));

            assertEquals(Copper.of(4), values.all().get("a:new"));
        }

        @Test
        void sellsAsOfAnotherItemLeavesARemovedItemRemoved() {
            changes = new ValueOverrides(Map.of("a:fancy", 0L), Map.of(), Map.of("a:new", "a:log"));

            assertFalse(values.all().containsKey("a:fancy"));
        }

        @Test
        void sellsAsOfAnItemBeatsItsTagSetToZero() {
            tags = Map.of("c:t", Set.of("a:new"));
            changes = new ValueOverrides(Map.of(), Map.of("c:t", 0L), Map.of("a:new", "a:log"));

            assertEquals(Copper.of(4), values.all().get("a:new"));
        }

        @Test
        void sellsAsIgnoresEntriesThatLeadInACircle() {
            changes = new ValueOverrides(Map.of(), Map.of(), Map.of("a:x", "a:y", "a:y", "a:x"));

            assertEquals(Map.of("a:fancy", "a:gem"), values.sellsAs());
        }
    }
}
