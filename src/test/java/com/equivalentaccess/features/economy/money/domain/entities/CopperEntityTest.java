package com.equivalentaccess.features.economy.money.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CopperEntity}. */
class CopperEntityTest {
    /** Cases for {@code Copper} as a whole. */
    @Nested
    @DisplayName("Class Copper behaves correctly")
    class Amounts {
        /** Equal fractions are equal amounts. */
        @Test
        void copperKeepsAFractionInItsLowestTerms() {
            assertEquals(CopperEntity.of(1, 2), CopperEntity.of(3, 6));
        }

        /** A negative amount or a zero divisor is refused. */
        @Test
        void copperBelowZeroIsRejected() {
            assertThrows(IllegalArgumentException.class, () -> CopperEntity.of(-1));
            assertThrows(IllegalArgumentException.class, () -> CopperEntity.of(1, 0));
        }
    }

    /** Cases for {@code roundedUp()}. */
    @Nested
    @DisplayName("Method roundedUp() behaves correctly")
    class RoundedUp {
        /** Any part of a copper rounds up. */
        @Test
        void roundedUpOfAFractionIsTheNextCopper() {
            assertEquals(1, CopperEntity.of(3, 8).roundedUp());
            assertEquals(32, CopperEntity.of(1, 2).times(64).roundedUp());
        }

        /** Rounding up cannot overflow. */
        @Test
        void roundedUpOfTooMuchStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, CopperEntity.of(Long.MAX_VALUE).times(2).roundedUp());
        }
    }

    /** Cases for {@code countIn()}. */
    @Nested
    @DisplayName("Method countIn() behaves correctly")
    class CountIn {
        /** A balance pays for only whole prices. */
        @Test
        void countInABalanceCountsHowManyItPays() {
            assertEquals(5, CopperEntity.of(1, 2).countIn(2) + 1);
            assertEquals(2, CopperEntity.of(3, 2).countIn(4));
        }

        /** A free item or an empty balance counts none. */
        @Test
        void countInOfNothingIsZero() {
            assertEquals(0, CopperEntity.ZERO.countIn(100));
            assertEquals(0, CopperEntity.of(1).countIn(0));
        }
    }

    /** Cases for {@code minus()}. */
    @Nested
    @DisplayName("Method minus() behaves correctly")
    class Minus {
        /** Taking more than there is stops at zero. */
        @Test
        void minusOfMoreThanThereIsLeavesNothing() {
            assertEquals(CopperEntity.ZERO, CopperEntity.of(1).minus(CopperEntity.of(2)));
            assertEquals(CopperEntity.of(1, 2), CopperEntity.of(1).minus(CopperEntity.of(1, 2)));
        }
    }

    /** Cases for {@code parse()}. */
    @Nested
    @DisplayName("Method parse() behaves correctly")
    class Parse {
        /** An amount's own text reads back the same. */
        @Test
        void parseReadsWhatIsWritten() {
            assertEquals(
                    CopperEntity.of(3, 8), CopperEntity.parse(CopperEntity.of(3, 8).toString()));
            assertEquals(CopperEntity.of(7), CopperEntity.parse("7"));
        }

        /** Words are not an amount. */
        @Test
        void parseOfOtherTextThrows() {
            assertThrows(IllegalArgumentException.class, () -> CopperEntity.parse("many"));
        }
    }

    /** Cases for {@code compareTo()}. */
    @Nested
    @DisplayName("Method compareTo() behaves correctly")
    class CompareTo {
        /** Fractions sort by their size. */
        @Test
        void compareToOrdersFractions() {
            assertTrue(CopperEntity.of(1, 3).compareTo(CopperEntity.of(1, 2)) < 0);
        }
    }
}
