package com.equivalentaccess.features.economy.money.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Copper}. */
class CopperTest {
    /** Cases for {@code Copper} as a whole. */
    @Nested
    @DisplayName("Class Copper behaves correctly")
    class Amounts {
        /** Equal fractions are equal amounts. */
        @Test
        void copperKeepsAFractionInItsLowestTerms() {
            assertEquals(Copper.of(1, 2), Copper.of(3, 6));
        }

        /** A negative amount or a zero divisor is refused. */
        @Test
        void copperBelowZeroIsRejected() {
            assertThrows(IllegalArgumentException.class, () -> Copper.of(-1));
            assertThrows(IllegalArgumentException.class, () -> Copper.of(1, 0));
        }
    }

    /** Cases for {@code roundedUp()}. */
    @Nested
    @DisplayName("Method roundedUp() behaves correctly")
    class RoundedUp {
        /** Any part of a copper rounds up. */
        @Test
        void roundedUpOfAFractionIsTheNextCopper() {
            assertEquals(1, Copper.of(3, 8).roundedUp());
            assertEquals(32, Copper.of(1, 2).times(64).roundedUp());
        }

        /** Rounding up cannot overflow. */
        @Test
        void roundedUpOfTooMuchStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, Copper.of(Long.MAX_VALUE).times(2).roundedUp());
        }
    }

    /** Cases for {@code countIn()}. */
    @Nested
    @DisplayName("Method countIn() behaves correctly")
    class CountIn {
        /** A balance pays for only whole prices. */
        @Test
        void countInABalanceCountsHowManyItPays() {
            assertEquals(5, Copper.of(1, 2).countIn(2) + 1);
            assertEquals(2, Copper.of(3, 2).countIn(4));
        }

        /** A free item or an empty balance counts none. */
        @Test
        void countInOfNothingIsZero() {
            assertEquals(0, Copper.ZERO.countIn(100));
            assertEquals(0, Copper.of(1).countIn(0));
        }
    }

    /** Cases for {@code minus()}. */
    @Nested
    @DisplayName("Method minus() behaves correctly")
    class Minus {
        /** Taking more than there is stops at zero. */
        @Test
        void minusOfMoreThanThereIsLeavesNothing() {
            assertEquals(Copper.ZERO, Copper.of(1).minus(Copper.of(2)));
            assertEquals(Copper.of(1, 2), Copper.of(1).minus(Copper.of(1, 2)));
        }
    }

    /** Cases for {@code parse()}. */
    @Nested
    @DisplayName("Method parse() behaves correctly")
    class Parse {
        /** An amount's own text reads back the same. */
        @Test
        void parseReadsWhatIsWritten() {
            assertEquals(Copper.of(3, 8), Copper.parse(Copper.of(3, 8).toString()));
            assertEquals(Copper.of(7), Copper.parse("7"));
        }

        /** Words are not an amount. */
        @Test
        void parseOfOtherTextThrows() {
            assertThrows(IllegalArgumentException.class, () -> Copper.parse("many"));
        }
    }

    /** Cases for {@code compareTo()}. */
    @Nested
    @DisplayName("Method compareTo() behaves correctly")
    class CompareTo {
        /** Fractions sort by their size. */
        @Test
        void compareToOrdersFractions() {
            assertTrue(Copper.of(1, 3).compareTo(Copper.of(1, 2)) < 0);
        }
    }
}
