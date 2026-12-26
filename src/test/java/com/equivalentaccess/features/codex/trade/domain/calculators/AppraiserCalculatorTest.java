package com.equivalentaccess.features.codex.trade.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.trade.domain.entities.SaleQuoteEntity;
import com.equivalentaccess.features.codex.trade.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.value.domain.entities.FixedValuesEntity;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AppraiserCalculator}. */
class AppraiserCalculatorTest {
    /** Values for a box and a gem, and none for a rock. */
    private final AppraiserCalculator appraiser =
            new AppraiserCalculator(
                    new PriceListService(
                            () ->
                                    Map.of(
                                            "a:gem",
                                            CopperEntity.of(100),
                                            "a:box",
                                            CopperEntity.of(40)),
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
                                    () -> Map.of("a:slab", CopperEntity.of(1, 2)),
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
                                    () ->
                                            Map.of(
                                                    "a:box",
                                                    CopperEntity.of(1),
                                                    "a:bit",
                                                    CopperEntity.of(1, 3)),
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
                                    new FixedValuesEntity(
                                            Map.of("a:fancy", CopperEntity.of(20)),
                                            Map.of("a:fancy", "a:book")),
                                    () -> new EconomySettingsEntity(100, 100)));

            SaleQuoteEntity quote = books.appraise(stack("a:fancy", 1));

            assertEquals(20, quote.total());
            assertEquals(Set.of("a:book"), quote.learns());
        }
    }
}
