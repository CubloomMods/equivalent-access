package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.domain.entities.PriceTagEntity;
import java.util.List;
import java.util.OptionalLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PriceHintCalculator}. */
class PriceHintCalculatorTest {
    /** What selling the whole stack pays. */
    private static final PriceTagEntity SELLS = new PriceTagEntity(Enums.PriceLine.SELLS_FOR, 640);

    /** What buying one costs. */
    private static final PriceTagEntity BUY = new PriceTagEntity(Enums.PriceLine.BUY, 14);

    /** What selling one pays. */
    private static final PriceTagEntity EACH = new PriceTagEntity(Enums.PriceLine.EACH, 10);

    /** Cases for {@code held()}. */
    @Nested
    @DisplayName("Method held() behaves correctly")
    class Held {
        /** A carried stack shows only its sale value. */
        @Test
        void heldShowsOnlyWhatTheStackSellsFor() {
            assertEquals(
                    List.of(SELLS),
                    PriceHintCalculator.held(640, OptionalLong.of(14), 10, 64, false));
        }

        /** Shift also shows the buy and single prices. */
        @Test
        void heldWithShiftAddsTheBuyAndSinglePrices() {
            assertEquals(
                    List.of(SELLS, BUY, EACH),
                    PriceHintCalculator.held(640, OptionalLong.of(14), 10, 64, true));
        }

        /** What cannot be bought shows no buy price. */
        @Test
        void heldWithoutABuyPriceLeavesItOut() {
            assertEquals(
                    List.of(SELLS, EACH),
                    PriceHintCalculator.held(640, OptionalLong.empty(), 10, 64, true));
        }

        /** A single item does not show the same sale twice. */
        @Test
        void heldOfOneItemDoesNotRepeatItsPrice() {
            assertEquals(
                    List.of(SELLS, BUY),
                    PriceHintCalculator.held(640, OptionalLong.of(14), 640, 1, true));
        }
    }

    /** Cases for {@code offered()}. */
    @Nested
    @DisplayName("Method offered() behaves correctly")
    class Offered {
        /** A catalogue entry shows only its cost. */
        @Test
        void offeredShowsOnlyWhatOneCosts() {
            assertEquals(List.of(BUY), PriceHintCalculator.offered(14, 10, false));
        }

        /** Shift also shows what selling one pays. */
        @Test
        void offeredWithShiftAddsWhatOnePays() {
            assertEquals(List.of(BUY, EACH), PriceHintCalculator.offered(14, 10, true));
        }
    }
}
