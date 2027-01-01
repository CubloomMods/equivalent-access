package com.equivalentaccess.features.codex.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link TradeStackEntity}. */
class TradeStackEntityTest {
    /** An arrow, fired normally or made by the weapon. */
    private static TradeStackEntity arrow(boolean conjured) {
        return new TradeStackEntity("a:arrow", 1, 0, 0, conjured, List.of(), conjured, false);
    }

    /** Cases for {@code TradeStack} as a whole. */
    @Nested
    @DisplayName("Class TradeStack behaves correctly")
    class Contents {
        /** Extra arrows a weapon conjures are not contents worth anything. */
        @Test
        void contentsOfAMultishotLoadKeepOnlyTheArrowThatWasUsed() {
            TradeStackEntity crossbow =
                    new TradeStackEntity(
                            "a:crossbow",
                            1,
                            0,
                            0,
                            true,
                            List.of(arrow(false), arrow(true), arrow(true)));

            assertEquals(List.of(arrow(false)), crossbow.contents());
        }

        /** A weapon holding only conjured arrows sells without a question. */
        @Test
        void needsConfirmationOfAStackHoldingOnlyConjuredCopiesIsFalse() {
            TradeStackEntity crossbow =
                    new TradeStackEntity("a:crossbow", 1, 0, 0, false, List.of(arrow(true)));

            assertFalse(crossbow.needsConfirmation());
        }
    }

    /** Cases for {@code holdsALock()}. */
    @Nested
    @DisplayName("Method holdsALock() behaves correctly")
    class HoldsALock {
        /** A sword the player locked. */
        private final TradeStackEntity locked =
                new TradeStackEntity("a:sword", 1, 0, 0, false, List.of(), false, true);

        /** A locked item counts as locked. */
        @Test
        void holdsALockOfALockedItemIsTrue() {
            assertTrue(locked.holdsALock());
        }

        /** A lock deep inside a box is still seen. */
        @Test
        void holdsALockOfAHolderOfALockedItemIsTrue() {
            TradeStackEntity box = new TradeStackEntity("a:box", 1, 0, 0, false, List.of(locked));
            TradeStackEntity chest = new TradeStackEntity("a:chest", 1, 0, 0, false, List.of(box));

            assertTrue(chest.holdsALock());
        }

        /** An ordinary item holds no lock. */
        @Test
        void holdsALockOfAnUnlockedItemIsFalse() {
            assertFalse(arrow(false).holdsALock());
        }
    }

    /** Cases for {@code worstHolding()}. */
    @Nested
    @DisplayName("Method worstHolding() behaves correctly")
    class WorstHolding {
        /** A bag whose holding was judged this way. */
        private TradeStackEntity holding(Enums.Holding holding, TradeStackEntity... inside) {
            return new TradeStackEntity(
                    "a:bag", 1, 0, 0, false, List.of(inside), false, false, holding);
        }

        /** A container is as uncertain as the worst thing in it. */
        @Test
        void worstHoldingTakesTheWorstOfTheItemAndItsContents() {
            TradeStackEntity box =
                    holding(
                            Enums.Holding.UNKNOWN,
                            holding(Enums.Holding.EMPTY, holding(Enums.Holding.HOLDS)));

            assertEquals(Enums.Holding.HOLDS, box.worstHolding());
        }

        /** Only an uncertain holding asks first. */
        @Test
        void needsConfirmationOfAnUnknownHoldingIsTrue() {
            assertTrue(holding(Enums.Holding.UNKNOWN).needsConfirmation());
            assertFalse(holding(Enums.Holding.EMPTY).needsConfirmation());
        }
    }

    /** Cases for {@code holdsAny()}. */
    @Nested
    @DisplayName("Method holdsAny() behaves correctly")
    class HoldsAny {
        /** The item itself and anything inside it count, at any depth. */
        @Test
        void holdsAnyLooksAtTheItemAndEverythingInside() {
            TradeStackEntity gem = new TradeStackEntity("a:gem", 1, 0, 0, false, List.of());
            TradeStackEntity bag = new TradeStackEntity("a:bag", 1, 0, 0, false, List.of(gem));
            TradeStackEntity box = new TradeStackEntity("a:box", 1, 0, 0, false, List.of(bag));

            assertTrue(box.holdsAny("a:box"::equals));
            assertTrue(box.holdsAny("a:gem"::equals));
            assertFalse(box.holdsAny("a:rock"::equals));
        }
    }
}
