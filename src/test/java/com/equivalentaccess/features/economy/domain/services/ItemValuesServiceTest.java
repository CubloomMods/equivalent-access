package com.equivalentaccess.features.economy.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ItemValuesService}. */
class ItemValuesServiceTest {
    /** The pack's changes in force. */
    private ValueOverridesEntity changes = ValueOverridesEntity.NONE;

    /** The game's tags. */
    private Map<String, Set<String>> tags = Map.of();

    /** Grows when the game's data is reloaded. */
    private long generation;

    /** The game's recipes. */
    private List<RecipeEntity> recipes =
            List.of(new RecipeEntity("a:plank", 4, List.of(List.of("a:log"))));

    private final ItemValuesService values =
            new ItemValuesService(
                    new ShippedValuesEntity(
                            Map.of("a:log", AmountEntity.of(4), "a:gem", AmountEntity.of(500)),
                            Map.of("a:wet", "a:gem"),
                            Map.of("a:fancy", "a:gem")),
                    () -> changes,
                    new GameItemsGateway() {
                        /** The test's items of a tag. */
                        @Override
                        public Set<String> tagged(String tagId) {
                            return tags.getOrDefault(tagId, Set.of());
                        }

                        /** The test's recipes. */
                        @Override
                        public List<RecipeEntity> recipes() {
                            return recipes;
                        }

                        /** What the test says an ingredient hands back. */
                        @Override
                        public Optional<String> leftBehind(String itemId) {
                            return Optional.empty();
                        }

                        /** The test's count of reloads. */
                        @Override
                        public long generation() {
                            return generation;
                        }
                    });

    /** Changes to items and tags, without stand-ins. */
    private static ValueOverridesEntity changed(Map<String, Long> items, Map<String, Long> tags) {
        return new ValueOverridesEntity(items, tags, Map.of());
    }

    /** Cases for {@code all()}. */
    @Nested
    @DisplayName("Method all() behaves correctly")
    class All {
        /** A pack can price everything itself. */
        @Test
        void allWithoutBuiltInValuesHasOnlyThePacksAndTheirRecipes() {
            changes = new ValueOverridesEntity(Map.of("a:log", 8L), Map.of(), Map.of(), false);

            assertEquals(AmountEntity.of(8), values.all().get("a:log"));
            assertEquals(AmountEntity.of(2), values.all().get("a:plank"));
            assertFalse(values.all().containsKey("a:gem"));
        }

        /** With no changes, the shipped values stand. */
        @Test
        void allWithoutChangesReturnsTheDefaults() {
            assertEquals(AmountEntity.of(4), values.all().get("a:log"));
        }

        /** A change replaces a value or adds one. */
        @Test
        void allReplacesAndAddsItemValues() {
            changes = changed(Map.of("a:gem", 800L, "b:new", 2L), Map.of());

            assertEquals(AmountEntity.of(800), values.all().get("a:gem"));
            assertEquals(AmountEntity.of(2), values.all().get("b:new"));
        }

        /** Zero removes an item's value. */
        @Test
        void allLeavesOutAnItemSetToZero() {
            changes = changed(Map.of("a:gem", 0L), Map.of());

            assertFalse(values.all().containsKey("a:gem"));
        }

        /** An item's own change wins over its tag's. */
        @Test
        void allPrefersAnItemOverItsTag() {
            tags = Map.of("c:logs", Set.of("a:log", "a:other"));
            changes = changed(Map.of("a:log", 9L), Map.of("c:logs", 6L));

            assertEquals(AmountEntity.of(9), values.all().get("a:log"));
            assertEquals(AmountEntity.of(6), values.all().get("a:other"));
        }

        /** Of two tags, the later name wins. */
        @Test
        void allTakesTheLaterNamedOfTwoTags() {
            tags = Map.of("c:a", Set.of("a:log"), "c:b", Set.of("a:log"));
            changes = changed(Map.of(), Map.of("c:b", 7L, "c:a", 6L));

            assertEquals(AmountEntity.of(7), values.all().get("a:log"));
        }

        /** A tag can price new items and remove old ones. */
        @Test
        void allLetsATagAddAndRemoveItems() {
            tags = Map.of("c:new", Set.of("b:new"), "c:gems", Set.of("a:gem"));
            changes = changed(Map.of(), Map.of("c:new", 3L, "c:gems", 0L));

            assertEquals(AmountEntity.of(3), values.all().get("b:new"));
            assertFalse(values.all().containsKey("a:gem"));
        }

        /** An item set to zero stays out despite its tag. */
        @Test
        void allLetsAnItemSetToZeroBeatItsTag() {
            tags = Map.of("c:logs", Set.of("a:log"));
            changes = changed(Map.of("a:log", 0L), Map.of("c:logs", 6L));

            assertFalse(values.all().containsKey("a:log"));
        }

        /** Recipes are priced from the changed values. */
        @Test
        void allPricesFromGameRecipesAndTheChanges() {
            recipes =
                    List.of(
                            new RecipeEntity("a:plank", 4, List.of(List.of("a:log"))),
                            new RecipeEntity("a:table", 1, List.of(List.of("a:plank"))));
            changes = changed(Map.of("a:log", 8L), Map.of());

            assertEquals(AmountEntity.of(2), values.all().get("a:plank"));
            assertEquals(AmountEntity.of(2), values.all().get("a:table"));
        }

        /** A removed item gets no price back from a recipe. */
        @Test
        void allGivesARemovedItemNoValueFromARecipeEither() {
            changes = changed(Map.of("a:plank", 0L), Map.of());

            assertFalse(values.all().containsKey("a:plank"));
        }

        /** A follower follows until it has its own price. */
        @Test
        void allLetsAFollowingItemFollowUntilItIsPriced() {
            changes = changed(Map.of("a:gem", 7L), Map.of());
            assertEquals(AmountEntity.of(7), values.all().get("a:wet"));

            changes = changed(Map.of("a:gem", 7L, "a:wet", 9L), Map.of());
            assertEquals(AmountEntity.of(9), values.all().get("a:wet"));
        }

        /** A stand-in can be removed or priced on its own. */
        @Test
        void allLetsWhatSellsAsAnotherItemBeRemovedOrPricedByItself() {
            assertEquals(AmountEntity.of(500), values.all().get("a:fancy"));

            changes = changed(Map.of("a:fancy", 0L), Map.of());
            assertFalse(values.all().containsKey("a:fancy"));
            assertEquals(AmountEntity.of(500), values.all().get("a:gem"));

            changes = changed(Map.of("a:fancy", 900L), Map.of());
            assertEquals(AmountEntity.of(900), values.all().get("a:fancy"));
            assertEquals("a:gem", values.sellsAs().get("a:fancy"));
        }

        /** Values are built again only after a change or a reload. */
        @Test
        void allIsKeptUntilChangesOrTheGameDo() {
            Map<String, AmountEntity> first = values.all();
            assertSame(first, values.all());

            tags = Map.of("c:logs", Set.of("a:log"));
            changes = changed(Map.of(), Map.of("c:logs", 6L));
            assertEquals(AmountEntity.of(6), values.all().get("a:log"));

            tags = Map.of();
            generation++;
            assertEquals(AmountEntity.of(4), values.all().get("a:log"));
        }
    }

    /** Cases for {@code sellsAs()}. */
    @Nested
    @DisplayName("Method sellsAs() behaves correctly")
    class SellsAs {
        /** A pack's stand-ins are followed link by link. */
        @Test
        void sellsAsLetsThePackSendAnItemElsewhereAndFollowsChains() {
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of(), Map.of("a:fancy", "a:log", "a:new", "a:fancy"));

            assertEquals(Map.of("a:fancy", "a:log", "a:new", "a:log"), values.sellsAs());
            assertEquals(AmountEntity.of(4), values.all().get("a:new"));
        }

        /** An item's stand-in wins over its tag's price. */
        @Test
        void sellsAsOfAnItemBeatsThePriceOfItsTag() {
            tags = Map.of("c:t", Set.of("a:new"));
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of("c:t", 99L), Map.of("a:new", "a:log"));

            assertEquals(AmountEntity.of(4), values.all().get("a:new"));
        }

        /** A stand-in does not revive a removed item. */
        @Test
        void sellsAsOfAnotherItemLeavesARemovedItemRemoved() {
            changes =
                    new ValueOverridesEntity(
                            Map.of("a:fancy", 0L), Map.of(), Map.of("a:new", "a:log"));

            assertFalse(values.all().containsKey("a:fancy"));
        }

        /** An item's stand-in wins over its tag set to zero. */
        @Test
        void sellsAsOfAnItemBeatsItsTagSetToZero() {
            tags = Map.of("c:t", Set.of("a:new"));
            changes =
                    new ValueOverridesEntity(Map.of(), Map.of("c:t", 0L), Map.of("a:new", "a:log"));

            assertEquals(AmountEntity.of(4), values.all().get("a:new"));
        }

        /** Stand-ins that form a loop are dropped. */
        @Test
        void sellsAsIgnoresEntriesThatLeadInACircle() {
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of(), Map.of("a:x", "a:y", "a:y", "a:x"));

            assertEquals(Map.of("a:fancy", "a:gem"), values.sellsAs());
        }
    }
}
