package com.equivalentaccess.features.trade.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TradeStackTest {
    private static TradeStack arrow(boolean conjured) {
        return new TradeStack("a:arrow", 1, 0, 0, conjured, List.of(), conjured, false);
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

    @Nested
    @DisplayName("Method holdsALock() behaves correctly")
    class HoldsALock {
        private final TradeStack locked =
                new TradeStack("a:sword", 1, 0, 0, false, List.of(), false, true);

        @Test
        void holdsALockOfALockedItemIsTrue() {
            assertTrue(locked.holdsALock());
        }

        @Test
        void holdsALockOfAHolderOfALockedItemIsTrue() {
            TradeStack box = new TradeStack("a:box", 1, 0, 0, false, List.of(locked));
            TradeStack chest = new TradeStack("a:chest", 1, 0, 0, false, List.of(box));

            assertTrue(chest.holdsALock());
        }

        @Test
        void holdsALockOfAnUnlockedItemIsFalse() {
            assertFalse(arrow(false).holdsALock());
        }
    }

    @Nested
    @DisplayName("Method worstHolding() behaves correctly")
    class WorstHolding {
        private TradeStack holding(Enums.Holding holding, TradeStack... inside) {
            return new TradeStack("a:bag", 1, 0, 0, false, List.of(inside), false, false, holding);
        }

        @Test
        void worstHoldingTakesTheWorstOfTheItemAndItsContents() {
            TradeStack box =
                    holding(
                            Enums.Holding.UNKNOWN,
                            holding(Enums.Holding.EMPTY, holding(Enums.Holding.HOLDS)));

            assertEquals(Enums.Holding.HOLDS, box.worstHolding());
        }

        @Test
        void needsConfirmationOfAnUnknownHoldingIsTrue() {
            assertTrue(holding(Enums.Holding.UNKNOWN).needsConfirmation());
            assertFalse(holding(Enums.Holding.EMPTY).needsConfirmation());
        }
    }
}
