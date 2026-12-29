package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueBookEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ValueBookCalculator}. */
class ValueBookCalculatorTest {
    /** A log, a gem and a potion that stands for its bottle; planks follow from the log. */
    private static final ShippedValuesEntity SHIPPED =
            new ShippedValuesEntity(
                    Map.of("a:log", AmountEntity.of(4), "a:bottle", AmountEntity.of(2)),
                    Map.of(),
                    Map.of("a:potion", "a:bottle"));

    /** A game with one tag, a plank recipe and a recipe made from the potion. */
    private final GameItemsGateway game =
            new GameItemsGateway() {
                /** The test's one tag. */
                @Override
                public Set<String> tagged(String tagId) {
                    return tagId.equals("c:ores") ? Set.of("a:ore") : Set.of();
                }

                /** The test's recipes. */
                @Override
                public List<RecipeEntity> recipes() {
                    return List.of(
                            new RecipeEntity("a:plank", 4, List.of(List.of("a:log"))),
                            new RecipeEntity(
                                    "a:brew", 1, List.of(List.of("a:potion"), List.of("a:log"))),
                            new RecipeEntity("a:chair", 1, List.of(List.of("a:modded"))));
                }

                /** Nothing is handed back. */
                @Override
                public Optional<String> leftBehind(String itemId) {
                    return Optional.empty();
                }

                /** The game never reloads here. */
                @Override
                public long generation() {
                    return 0;
                }
            };

    /** The book for these changes. */
    private ValueBookEntity book(
            Map<String, Long> items, Map<String, Long> tags, Map<String, Optional<String>> learns) {
        return ValueBookCalculator.calculate(
                SHIPPED, new ValueOverridesEntity(items, tags, learns), game);
    }

    /** An origin with what it names. */
    private static ValueOriginEntity origin(Enums.ValueOrigin kind, String... from) {
        return new ValueOriginEntity(kind, List.of(from));
    }

    /** Cases for {@code calculate()}. */
    @Nested
    @DisplayName("Method calculate() behaves correctly")
    class Calculate {
        /** What is made from a shipped stand-in is priced from the copied value. */
        @Test
        void calculatePricesARecipeMadeFromAStandIn() {
            ValueBookEntity book = book(Map.of(), Map.of(), Map.of());

            assertEquals(AmountEntity.of(6), book.values().get("a:brew"));
        }

        /** So is what is made from an item the pack sends to another. */
        @Test
        void calculatePricesARecipeMadeFromAPacksStandIn() {
            ValueBookEntity book =
                    book(Map.of(), Map.of(), Map.of("a:modded", Optional.of("a:log")));

            assertEquals(AmountEntity.of(4), book.values().get("a:chair"));
        }

        /** Each value says where it comes from. */
        @Test
        void calculateRecordsWhereEachValueComesFrom() {
            ValueBookEntity book = book(Map.of("a:gem", 9L), Map.of("c:ores", 3L), Map.of());

            assertEquals(origin(Enums.ValueOrigin.PACK_ITEM), book.origins().get("a:gem"));
            assertEquals(origin(Enums.ValueOrigin.PACK_TAG, "c:ores"), book.origins().get("a:ore"));
            assertEquals(origin(Enums.ValueOrigin.BUILT_IN), book.origins().get("a:log"));
            assertEquals(origin(Enums.ValueOrigin.RECIPE), book.origins().get("a:plank"));
            assertEquals(
                    origin(Enums.ValueOrigin.COPIED, "a:bottle"), book.origins().get("a:potion"));
        }

        /** An item set to 0 is recorded as removed and has no value. */
        @Test
        void calculateRecordsAnItemSetToZero() {
            ValueBookEntity book = book(Map.of("a:log", 0L), Map.of(), Map.of());

            assertFalse(book.values().containsKey("a:log"));
            assertEquals(origin(Enums.ValueOrigin.REMOVED), book.origins().get("a:log"));
            assertFalse(book.origins().containsKey("a:plank"));
        }

        /** Naming an item beats a tag's 0, and the value is then a copy. */
        @Test
        void calculateCopiesOverATagSetToZeroWhenTheItemIsNamed() {
            ValueBookEntity book =
                    book(Map.of(), Map.of("c:ores", 0L), Map.of("a:ore", Optional.of("a:log")));

            assertEquals(AmountEntity.of(4), book.values().get("a:ore"));
            assertEquals(origin(Enums.ValueOrigin.COPIED, "a:log"), book.origins().get("a:ore"));
        }

        /** Without the built-in values nothing is built in. */
        @Test
        void calculateWithoutBuiltInValuesHasOnlyThePacks() {
            ValueBookEntity book =
                    ValueBookCalculator.calculate(
                            SHIPPED,
                            new ValueOverridesEntity(
                                    Map.of("a:gem", 9L), Map.of(), Map.of(), false),
                            game);

            assertEquals(Set.of("a:gem"), book.values().keySet());
        }
    }
}
