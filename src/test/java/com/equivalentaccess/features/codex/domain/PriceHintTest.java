package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PriceHint}. */
class PriceHintTest {
    /** What selling the whole stack pays. */
    private static final PriceTag SELLS = new PriceTag(Enums.PriceLine.SELLS_FOR, 640);

    /** What buying one costs. */
    private static final PriceTag BUY = new PriceTag(Enums.PriceLine.BUY, 14);

    /** What selling one pays. */
    private static final PriceTag EACH = new PriceTag(Enums.PriceLine.EACH, 10);

    /** Cases for {@code held()}. */
    @Nested
    @DisplayName("Method held() behaves correctly")
    class Held {
        /** A carried stack shows only its sale value. */
        @Test
        void heldShowsOnlyWhatTheStackSellsFor() {
            assertEquals(List.of(SELLS), PriceHint.held(640, 14, 10, 64, false));
        }

        /** Shift also shows the buy and single prices. */
        @Test
        void heldWithShiftAddsTheBuyAndSinglePrices() {
            assertEquals(List.of(SELLS, BUY, EACH), PriceHint.held(640, 14, 10, 64, true));
        }

        /** A single item does not show the same sale twice. */
        @Test
        void heldOfOneItemDoesNotRepeatItsPrice() {
            assertEquals(List.of(SELLS, BUY), PriceHint.held(640, 14, 640, 1, true));
        }
    }

    /** Cases for {@code offered()}. */
    @Nested
    @DisplayName("Method offered() behaves correctly")
    class Offered {
        /** A catalogue entry shows only its cost. */
        @Test
        void offeredShowsOnlyWhatOneCosts() {
            assertEquals(List.of(BUY), PriceHint.offered(14, 10, false));
        }

        /** Shift also shows what selling one pays. */
        @Test
        void offeredWithShiftAddsWhatOnePays() {
            assertEquals(List.of(BUY, EACH), PriceHint.offered(14, 10, true));
        }
    }
}
