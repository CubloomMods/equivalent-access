package com.equivalentaccess.features.trade.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TradeStackTest {
    private static TradeStack arrow(boolean conjured) {
        return new TradeStack("a:arrow", 1, 0, 0, conjured, List.of(), conjured);
    }

    @Nested
    @DisplayName("Class TradeStack behaves correctly")
    class Contents {
        @Test
        void contentsOfAMultishotLoadKeepOnlyTheArrowThatWasUsed() {
            TradeStack crossbow =
                    new TradeStack(
                            "a:crossbow",
                            1,
                            0,
                            0,
                            true,
                            List.of(arrow(false), arrow(true), arrow(true)));

            assertEquals(List.of(arrow(false)), crossbow.contents());
        }

        @Test
        void needsConfirmationOfAStackHoldingOnlyConjuredCopiesIsFalse() {
            TradeStack crossbow =
                    new TradeStack("a:crossbow", 1, 0, 0, false, List.of(arrow(true)));

            assertFalse(crossbow.needsConfirmation());
        }
    }
}
