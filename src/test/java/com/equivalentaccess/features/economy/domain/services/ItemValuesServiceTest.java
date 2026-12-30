package com.equivalentaccess.features.economy.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import java.util.HashMap;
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
                    new OverrideRepository() {
                        /** The test's changes. */
                        @Override
                        public ValueOverridesEntity get() {
                            return changes;
                        }

                        /** Nothing writes in these tests. */
                        @Override
                        public Optional<Failure> change(String itemId, Optional<Long> value) {
                            return Optional.empty();
                        }

                        /** No file in these tests. */
                        @Override
                        public boolean inFile(String key) {
                            return false;
                        }

                        /** Nor here. */
                        @Override
                        public Optional<Failure> teach(String itemId, Optional<String> target) {
                            return Optional.empty();
                        }
                    },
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

    /** Pack entries that name an item, from pairs of item and what it teaches. */
    private static Map<String, Optional<String>> teaching(String... pairs) {
        Map<String, Optional<String>> result = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            result.put(pairs[i], Optional.of(pairs[i + 1]));
        }
        return result;
    }

    /** What is taught, for entries that all teach something. */
    private static Map<String, String> ends(Map<String, Optional<String>> learns) {
        Map<String, String> result = new HashMap<>();
        learns.forEach((item, other) -> result.put(item, other.orElseThrow()));
        return result;
    }

    /** The values the service worked out. */
    private Map<String, AmountEntity> all() {
        Map<String, AmountEntity> result = new HashMap<>();
        values.items().forEach((id, item) -> item.value().ifPresent(v -> result.put(id, v)));
        return result;
    }

    /** What the items that are not simply themselves teach. */
    private Map<String, Optional<String>> learns() {
        Map<String, Optional<String>> result = new HashMap<>();
        values.items()
                .forEach((id, item) -> {
                    if (!item.teaches().equals(Optional.of(id))) result.put(id, item.teaches());
                });
        return result;
    }

    /** Cases for {@code all()}. */
    @Nested
    @DisplayName("Method all() behaves correctly")
    class All {
        /** A pack can price everything itself. */
        @Test
        void allWithoutBuiltInValuesHasOnlyThePacksAndTheirRecipes() {
            changes = new ValueOverridesEntity(Map.of("a:log", 8L), Map.of(), Map.of(), false);

            assertEquals(AmountEntity.of(8), all().get("a:log"));
            assertEquals(AmountEntity.of(2), all().get("a:plank"));
            assertFalse(all().containsKey("a:gem"));
        }

        /** With no changes, the shipped values stand. */
        @Test
        void allWithoutChangesReturnsTheDefaults() {
            assertEquals(AmountEntity.of(4), all().get("a:log"));
        }

        /** A change replaces a value or adds one. */
        @Test
        void allReplacesAndAddsItemValues() {
            changes = changed(Map.of("a:gem", 800L, "b:new", 2L), Map.of());

            assertEquals(AmountEntity.of(800), all().get("a:gem"));
            assertEquals(AmountEntity.of(2), all().get("b:new"));
        }

        /** Zero removes an item's value. */
        @Test
        void allLeavesOutAnItemSetToZero() {
            changes = changed(Map.of("a:gem", 0L), Map.of());

            assertFalse(all().containsKey("a:gem"));
        }

        /** An item's own change wins over its tag's. */
        @Test
        void allPrefersAnItemOverItsTag() {
            tags = Map.of("c:logs", Set.of("a:log", "a:other"));
            changes = changed(Map.of("a:log", 9L), Map.of("c:logs", 6L));

            assertEquals(AmountEntity.of(9), all().get("a:log"));
            assertEquals(AmountEntity.of(6), all().get("a:other"));
        }

        /** Of two tags, the later name wins. */
        @Test
        void allTakesTheLaterNamedOfTwoTags() {
            tags = Map.of("c:a", Set.of("a:log"), "c:b", Set.of("a:log"));
            changes = changed(Map.of(), Map.of("c:b", 7L, "c:a", 6L));

            assertEquals(AmountEntity.of(7), all().get("a:log"));
        }

        /** A tag can price new items and remove old ones. */
        @Test
        void allLetsATagAddAndRemoveItems() {
            tags = Map.of("c:new", Set.of("b:new"), "c:gems", Set.of("a:gem"));
            changes = changed(Map.of(), Map.of("c:new", 3L, "c:gems", 0L));

            assertEquals(AmountEntity.of(3), all().get("b:new"));
            assertFalse(all().containsKey("a:gem"));
        }

        /** An item set to zero stays out despite its tag. */
        @Test
        void allLetsAnItemSetToZeroBeatItsTag() {
            tags = Map.of("c:logs", Set.of("a:log"));
            changes = changed(Map.of("a:log", 0L), Map.of("c:logs", 6L));

            assertFalse(all().containsKey("a:log"));
        }

        /** Recipes are priced from the changed values. */
        @Test
        void allPricesFromGameRecipesAndTheChanges() {
            recipes =
                    List.of(
                            new RecipeEntity("a:plank", 4, List.of(List.of("a:log"))),
                            new RecipeEntity("a:table", 1, List.of(List.of("a:plank"))));
            changes = changed(Map.of("a:log", 8L), Map.of());

            assertEquals(AmountEntity.of(2), all().get("a:plank"));
            assertEquals(AmountEntity.of(2), all().get("a:table"));
        }

        /** A removed item gets no price back from a recipe. */
        @Test
        void allGivesARemovedItemNoValueFromARecipeEither() {
            changes = changed(Map.of("a:plank", 0L), Map.of());

            assertFalse(all().containsKey("a:plank"));
        }

        /** A follower follows until it has its own price. */
        @Test
        void allLetsAFollowingItemFollowUntilItIsPriced() {
            changes = changed(Map.of("a:gem", 7L), Map.of());
            assertEquals(AmountEntity.of(7), all().get("a:wet"));

            changes = changed(Map.of("a:gem", 7L, "a:wet", 9L), Map.of());
            assertEquals(AmountEntity.of(9), all().get("a:wet"));
        }

        /** A stand-in can be removed or priced on its own. */
        @Test
        void allLetsWhatSellsAsAnotherItemBeRemovedOrPricedByItself() {
            assertEquals(AmountEntity.of(500), all().get("a:fancy"));

            changes = changed(Map.of("a:fancy", 0L), Map.of());
            assertFalse(all().containsKey("a:fancy"));
            assertEquals(AmountEntity.of(500), all().get("a:gem"));

            changes = changed(Map.of("a:fancy", 900L), Map.of());
            assertEquals(AmountEntity.of(900), all().get("a:fancy"));
            assertEquals(Optional.of("a:gem"), learns().get("a:fancy"));
        }

        /** Values are built again only after a change or a reload. */
        @Test
        void allIsKeptUntilChangesOrTheGameDo() {
            Object first = values.items();
            assertSame(first, values.items());

            tags = Map.of("c:logs", Set.of("a:log"));
            changes = changed(Map.of(), Map.of("c:logs", 6L));
            assertEquals(AmountEntity.of(6), all().get("a:log"));

            tags = Map.of();
            generation++;
            assertEquals(AmountEntity.of(4), all().get("a:log"));
        }
    }

    /** Cases for {@code learns()}. */
    @Nested
    @DisplayName("Method learns() behaves correctly")
    class Learns {
        /** A pack's stand-ins are followed link by link. */
        @Test
        void learnsLetsThePackSendAnItemElsewhereAndFollowsChains() {
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of(), teaching("a:fancy", "a:log", "a:new", "a:fancy"));

            assertEquals(Map.of("a:fancy", "a:log", "a:new", "a:log"), ends(learns()));
            assertEquals(AmountEntity.of(4), all().get("a:new"));
        }

        /** An item's stand-in wins over its tag's price. */
        @Test
        void learnsOfAnItemBeatsThePriceOfItsTag() {
            tags = Map.of("c:t", Set.of("a:new"));
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of("c:t", 99L), teaching("a:new", "a:log"));

            assertEquals(AmountEntity.of(4), all().get("a:new"));
        }

        /** A stand-in does not revive a removed item. */
        @Test
        void learnsOfAnotherItemLeavesARemovedItemRemoved() {
            changes =
                    new ValueOverridesEntity(
                            Map.of("a:fancy", 0L), Map.of(), teaching("a:new", "a:log"));

            assertFalse(all().containsKey("a:fancy"));
        }

        /** An item's stand-in wins over its tag set to zero. */
        @Test
        void learnsOfAnItemBeatsItsTagSetToZero() {
            tags = Map.of("c:t", Set.of("a:new"));
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of("c:t", 0L), teaching("a:new", "a:log"));

            assertEquals(AmountEntity.of(4), all().get("a:new"));
        }

        /** Stand-ins that form a loop are dropped. */
        @Test
        void learnsIgnoresEntriesThatLeadInACircle() {
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of(), teaching("a:x", "a:y", "a:y", "a:x"));

            assertEquals(Map.of("a:fancy", "a:gem"), ends(learns()));
        }

        /** An item's own value beats the item it names, which it still teaches. */
        @Test
        void learnsKeepsTheItemsOwnValue() {
            changes =
                    new ValueOverridesEntity(
                            Map.of("a:new", 200L), Map.of(), teaching("a:new", "a:log"));

            assertEquals(AmountEntity.of(200), all().get("a:new"));
            assertEquals(Optional.of("a:log"), learns().get("a:new"));
        }

        /** An item's own value of zero stays untradable. */
        @Test
        void learnsDoesNotReviveAnItemSetToZero() {
            changes =
                    new ValueOverridesEntity(
                            Map.of("a:new", 0L), Map.of(), teaching("a:new", "a:log"));

            assertFalse(all().containsKey("a:new"));
        }

        /** Teaching nothing keeps the item's normal value, a tag's included. */
        @Test
        void learnsNothingKeepsTheNormalValue() {
            tags = Map.of("c:t", Set.of("a:log"));
            changes =
                    new ValueOverridesEntity(
                            Map.of(),
                            Map.of("c:t", 9L),
                            Map.of("a:log", Optional.empty(), "a:gem", Optional.empty()));

            assertEquals(AmountEntity.of(9), all().get("a:log"));
            assertEquals(AmountEntity.of(500), all().get("a:gem"));
            assertEquals(Optional.empty(), learns().get("a:gem"));
        }

        /** A shipped stand-in that teaches nothing is still worth what it stands for. */
        @Test
        void learnsNothingKeepsTheShippedStandInsValue() {
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of(), Map.of("a:fancy", Optional.empty()));

            assertEquals(AmountEntity.of(500), all().get("a:fancy"));
            assertEquals(Optional.empty(), learns().get("a:fancy"));
        }

        /** What leads to an item that teaches nothing teaches nothing too. */
        @Test
        void learnsNothingThroughAChain() {
            Map<String, Optional<String>> entries =
                    teaching("a:new", "a:other", "a:other", "a:gem");
            entries.put("a:gem", Optional.empty());
            changes = new ValueOverridesEntity(Map.of(), Map.of(), entries);

            assertEquals(Optional.empty(), learns().get("a:new"));
            assertEquals(Optional.empty(), learns().get("a:other"));
            assertEquals(Optional.empty(), learns().get("a:fancy"));
            assertEquals(AmountEntity.of(500), all().get("a:new"));
        }

        /** A pack's target replaces the shipped one, value and lesson alike. */
        @Test
        void learnsReplacesTheShippedTarget() {
            changes = new ValueOverridesEntity(Map.of(), Map.of(), teaching("a:fancy", "a:log"));

            assertEquals(Optional.of("a:log"), learns().get("a:fancy"));
            assertEquals(AmountEntity.of(4), all().get("a:fancy"));
        }

        /** A change to learns alone is noticed. */
        @Test
        void learnsIsBuiltAgainAfterALearnsOnlyChange() {
            all();
            changes =
                    new ValueOverridesEntity(Map.of(), Map.of(), Map.of("a:log", Optional.empty()));

            assertEquals(Optional.empty(), learns().get("a:log"));
        }

        /** A loop between a pack entry and a shipped one is dropped. */
        @Test
        void learnsIgnoresALoopThroughAShippedEntry() {
            changes = new ValueOverridesEntity(Map.of(), Map.of(), teaching("a:gem", "a:fancy"));

            assertEquals(Map.of(), learns());
        }

        /** A shipped stand-in keeps its own value while teaching nothing. */
        @Test
        void learnsNothingKeepsAStandInsOwnValue() {
            changes =
                    new ValueOverridesEntity(
                            Map.of("a:fancy", 7L), Map.of(), Map.of("a:fancy", Optional.empty()));

            assertEquals(AmountEntity.of(7), all().get("a:fancy"));
            assertEquals(Optional.empty(), learns().get("a:fancy"));
        }

        /** A shipped stand-in that names itself teaches itself and keeps the copied value. */
        @Test
        void learnsOfAStandInNamingItselfKeepsTheCopiedValue() {
            changes = new ValueOverridesEntity(Map.of(), Map.of(), teaching("a:fancy", "a:fancy"));

            assertEquals(AmountEntity.of(500), all().get("a:fancy"));
            assertEquals(Map.of(), learns());
        }

        /** What names such an item teaches it and is worth the same. */
        @Test
        void learnsOfAnItemNamingThatStandInTeachesIt() {
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of(), teaching("a:fancy", "a:fancy", "a:new", "a:fancy"));

            assertEquals(Optional.of("a:fancy"), learns().get("a:new"));
            assertEquals(AmountEntity.of(500), all().get("a:new"));
        }

        /** Naming itself is not naming another item, so a tag's price still counts. */
        @Test
        void learnsOfAStandInNamingItselfLetsItsTagPriceIt() {
            tags = Map.of("c:t", Set.of("a:fancy"));
            changes =
                    new ValueOverridesEntity(
                            Map.of(), Map.of("c:t", 9L), teaching("a:fancy", "a:fancy"));

            assertEquals(AmountEntity.of(9), all().get("a:fancy"));
        }
    }

    /** Cases for {@code origin()}. */
    @Nested
    @DisplayName("Method origin() behaves correctly")
    class Origin {
        /** A crafted item names what its recipe uses. */
        @Test
        void originOfACraftedItemNamesItsIngredients() {
            assertEquals(
                    Optional.of(new ValueOriginEntity(Enums.ValueOrigin.RECIPE, List.of("a:log"))),
                    values.origin("a:plank"));
        }

        /** An item without a value has no origin. */
        @Test
        void originOfAnUnknownItemIsEmpty() {
            assertEquals(Optional.empty(), values.origin("a:nothing"));
        }
    }
}
