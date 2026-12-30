package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.domain.entities.SaleQuoteEntity;
import com.equivalentaccess.features.codex.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.FixedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TextReadEntity;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AppraiserCalculator}. */
class AppraiserCalculatorTest {
    /** Values for these items, each learned as itself unless said otherwise. */
    private static FixedValuesEntity priced(
            Map<String, AmountEntity> values, Map<String, Optional<String>> learns) {
        Map<String, ItemValueEntity> items = new HashMap<>();
        values.forEach((id, value) ->
                items.put(
                        id,
                        new ItemValueEntity(
                                Optional.of(value),
                                learns.getOrDefault(id, Optional.of(id)),
                                Optional.empty())));
        learns.forEach((id, taught) ->
                items.putIfAbsent(
                        id, new ItemValueEntity(Optional.empty(), taught, Optional.empty())));
        return new FixedValuesEntity(items);
    }

    /** Values for a box and a gem, and none for a rock. */
    private final AppraiserCalculator appraiser =
            new AppraiserCalculator(
                    new PriceListService(
                            priced(
                                    Map.of(
                                            "a:gem",
                                            AmountEntity.of(100),
                                            "a:box",
                                            AmountEntity.of(40)),
                                    Map.of()),
                            () -> new EconomySettingsEntity(100, 75)));

    /** A stack with things inside. */
    private static TradeStackEntity stack(String id, int count, TradeStackEntity... inside) {
        return new TradeStackEntity(id, count, 0, 0, false, List.of(inside));
    }

    /** Cases for {@code appraise()}. */
    @Nested
    @DisplayName("Method appraise() behaves correctly")
    class Appraise {
        /** Every stack in a pile pays for its own contents. */
        @Test
        void appraiseOfAStackPaysEachWithItsContents() {
            SaleQuoteEntity quote = appraiser.appraise(stack("a:box", 2, stack("a:gem", 3)));

            assertEquals(2 * (30 + 225), quote.total());
            assertEquals(Set.of("a:box", "a:gem"), quote.learns());
        }

        /** Contents without a value are named. */
        @Test
        void appraiseListsWhatHasNoValue() {
            SaleQuoteEntity quote = appraiser.appraise(stack("a:box", 1, stack("a:rock", 1)));

            assertEquals(Set.of("a:rock"), quote.untradable());
        }

        /** A pile of halves rounds once, not per item. */
        @Test
        void appraiseOfAStackRoundsItsTotalOnce() {
            AppraiserCalculator halves =
                    new AppraiserCalculator(
                            new PriceListService(
                                    priced(Map.of("a:slab", AmountEntity.of(1, 2)), Map.of()),
                                    () -> new EconomySettingsEntity(100, 75)));

            assertEquals(24, halves.appraise(stack("a:slab", 64)).total());
            assertEquals(1, halves.appraise(stack("a:slab", 1)).total());
        }

        /** Fractions inside a container add up before rounding. */
        @Test
        void appraiseAddsFractionalContentsBeforeRounding() {
            AppraiserCalculator thirds =
                    new AppraiserCalculator(
                            new PriceListService(
                                    priced(
                                            Map.of(
                                                    "a:box",
                                                    AmountEntity.of(1),
                                                    "a:bit",
                                                    AmountEntity.of(1, 3)),
                                            Map.of()),
                                    () -> new EconomySettingsEntity(100, 100)));
            TradeStackEntity bit = stack("a:bit", 1);

            assertEquals(2, thirds.appraise(stack("a:box", 1, bit, bit, bit)).total());
        }

        /** A variant pays its own price but teaches the plain item. */
        @Test
        void appraiseOfAVariantPaysItsOwnValueAndTeachesItsBase() {
            AppraiserCalculator books =
                    new AppraiserCalculator(
                            new PriceListService(
                                    priced(
                                            Map.of("a:fancy", AmountEntity.of(20)),
                                            Map.of("a:fancy", Optional.of("a:book"))),
                                    () -> new EconomySettingsEntity(100, 100)));

            SaleQuoteEntity quote = books.appraise(stack("a:fancy", 1));

            assertEquals(20, quote.total());
            assertEquals(Set.of("a:book"), quote.learns());
            assertEquals(Set.of("a:book"), quote.lockKeys());
        }

        /** What teaches nothing is paid and lockable, but not learned. */
        @Test
        void appraiseOfAnItemThatTeachesNothingKeepsItsLockKey() {
            AppraiserCalculator rocks =
                    new AppraiserCalculator(
                            new PriceListService(
                                    priced(
                                            Map.of("a:rock", AmountEntity.of(8)),
                                            Map.of("a:rock", Optional.empty())),
                                    () -> new EconomySettingsEntity(100, 100)));

            SaleQuoteEntity quote = rocks.appraise(stack("a:rock", 1));

            assertEquals(8, quote.total());
            assertEquals(Set.of(), quote.learns());
            assertEquals(Set.of("a:rock"), quote.lockKeys());
        }

        /** Inside a container the same split holds, and what has no value is not lockable. */
        @Test
        void appraiseSplitsLearnsFromLockKeysInsideAContainer() {
            AppraiserCalculator rocks =
                    new AppraiserCalculator(
                            new PriceListService(
                                    priced(
                                            Map.of(
                                                    "a:box", AmountEntity.of(1),
                                                    "a:rock", AmountEntity.of(8)),
                                            Map.of("a:rock", Optional.empty())),
                                    () -> new EconomySettingsEntity(100, 100)));

            SaleQuoteEntity quote =
                    rocks.appraise(stack("a:box", 1, stack("a:rock", 1), stack("a:none", 1)));

            assertEquals(Set.of("a:box"), quote.learns());
            assertEquals(Set.of("a:box", "a:rock"), quote.lockKeys());
        }
    }

    /** A tome without a value of its own, priced by the spell in it. */
    private static final DataKeyEntity SPELL = new DataKeyEntity("a:spell", Optional.empty());

    /** Prices with that tome, learned as itself. */
    private static PriceListService tomes(Optional<AmountEntity> base) {
        return new PriceListService(
                new FixedValuesEntity(
                        Map.of(
                                "a:tome",
                                new ItemValueEntity(
                                        base,
                                        Optional.of("a:tome"),
                                        Optional.empty(),
                                        List.of(
                                                new TableRuleEntity(
                                                        SPELL,
                                                        Map.of("fire", AmountEntity.of(100))))))),
                () -> new EconomySettingsEntity(100, 75));
    }

    /** One stack of tomes holding a spell. */
    private static TradeStackEntity tome(int count, String spell) {
        return new TradeStackEntity("a:tome", count, 0, 0, false, List.of())
                .withData(Map.of(SPELL, new TextReadEntity(spell)));
    }

    /** Cases for variants. */
    @Nested
    @DisplayName("Method appraise() behaves correctly for variants")
    class Variants {
        /** A listed variant pays its price for every one of the stack. */
        @Test
        void appraisePaysAVariantsPrice() {
            AppraiserCalculator appraiser = new AppraiserCalculator(tomes(Optional.empty()));

            assertEquals(4800, appraiser.appraise(tome(64, "a:fire")).total());
            assertEquals(Set.of("a:tome"), appraiser.appraise(tome(1, "a:fire")).learns());
        }

        /** An unlisted variant of an item without a value cannot be sold. */
        @Test
        void appraiseOfAnUnlistedVariantWithoutAValueIsUntradable() {
            SaleQuoteEntity quote =
                    new AppraiserCalculator(tomes(Optional.empty())).appraise(tome(1, "a:ice"));

            assertEquals(Set.of("a:tome"), quote.untradable());
        }

        /** An unlisted variant keeps the item's own value. */
        @Test
        void appraiseOfAnUnlistedVariantPaysTheItemsValue() {
            AppraiserCalculator appraiser =
                    new AppraiserCalculator(tomes(Optional.of(AmountEntity.of(8))));

            assertEquals(6, appraiser.appraise(tome(1, "a:ice")).total());
        }
    }
}
