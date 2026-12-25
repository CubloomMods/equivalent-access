package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PriceHintTest {
    private static final PriceTag SELLS = new PriceTag(Enums.PriceLine.SELLS_FOR, 640);
    private static final PriceTag BUY = new PriceTag(Enums.PriceLine.BUY, 14);
    private static final PriceTag EACH = new PriceTag(Enums.PriceLine.EACH, 10);

    @Nested
    @DisplayName("Method held() behaves correctly")
    class Held {
        @Test
        void heldShowsOnlyWhatTheStackSellsFor() {
            assertEquals(List.of(SELLS), PriceHint.held(640, 14, 10, 64, false));
        }

        @Test
        void heldWithShiftAddsTheBuyAndSinglePrices() {
            assertEquals(List.of(SELLS, BUY, EACH), PriceHint.held(640, 14, 10, 64, true));
        }

        @Test
        void heldOfOneItemDoesNotRepeatItsPrice() {
            assertEquals(List.of(SELLS, BUY), PriceHint.held(640, 14, 640, 1, true));
        }
    }

    @Nested
    @DisplayName("Method offered() behaves correctly")
    class Offered {
        @Test
        void offeredShowsOnlyWhatOneCosts() {
            assertEquals(List.of(BUY), PriceHint.offered(14, 10, false));
        }

        @Test
        void offeredWithShiftAddsWhatOnePays() {
            assertEquals(List.of(BUY, EACH), PriceHint.offered(14, 10, true));
        }
    }
}
