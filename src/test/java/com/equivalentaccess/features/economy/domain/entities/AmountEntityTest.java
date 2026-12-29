package com.equivalentaccess.features.economy.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AmountEntity}. */
class AmountEntityTest {
    /** Cases for {@code Amount} as a whole. */
    @Nested
    @DisplayName("Class AmountEntity behaves correctly")
    class Amounts {
        /** Equal fractions are equal amounts. */
        @Test
        void amountKeepsAFractionInItsLowestTerms() {
            assertEquals(AmountEntity.of(1, 2), AmountEntity.of(3, 6));
        }

        /** A negative amount or a zero divisor is refused. */
        @Test
        void amountBelowZeroIsRejected() {
            assertThrows(IllegalArgumentException.class, () -> AmountEntity.of(-1));
            assertThrows(IllegalArgumentException.class, () -> AmountEntity.of(1, 0));
        }
    }

    /** Cases for {@code roundedUp()}. */
    @Nested
    @DisplayName("Method roundedUp() behaves correctly")
    class RoundedUp {
        /** Any part of one rounds up. */
        @Test
        void roundedUpOfAFractionIsTheNextWholeNumber() {
            assertEquals(1, AmountEntity.of(3, 8).roundedUp());
            assertEquals(32, AmountEntity.of(1, 2).times(64).roundedUp());
        }

        /** Rounding up cannot overflow. */
        @Test
        void roundedUpOfTooMuchStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, AmountEntity.of(Long.MAX_VALUE).times(2).roundedUp());
        }
    }

    /** Cases for {@code countIn()}. */
    @Nested
    @DisplayName("Method countIn() behaves correctly")
    class CountIn {
        /** A balance pays for only whole prices. */
        @Test
        void countInABalanceCountsHowManyItPays() {
            assertEquals(5, AmountEntity.of(1, 2).countIn(2) + 1);
            assertEquals(2, AmountEntity.of(3, 2).countIn(4));
        }

        /** A free item or an empty balance counts none. */
        @Test
        void countInOfNothingIsZero() {
            assertEquals(0, AmountEntity.ZERO.countIn(100));
            assertEquals(0, AmountEntity.of(1).countIn(0));
        }
    }

    /** Cases for {@code minus()}. */
    @Nested
    @DisplayName("Method minus() behaves correctly")
    class Minus {
        /** Taking more than there is stops at zero. */
        @Test
        void minusOfMoreThanThereIsLeavesNothing() {
            assertEquals(AmountEntity.ZERO, AmountEntity.of(1).minus(AmountEntity.of(2)));
            assertEquals(AmountEntity.of(1, 2), AmountEntity.of(1).minus(AmountEntity.of(1, 2)));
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
                    AmountEntity.of(3, 8), AmountEntity.parse(AmountEntity.of(3, 8).toString()));
            assertEquals(AmountEntity.of(7), AmountEntity.parse("7"));
        }

        /** Words are not an amount. */
        @Test
        void parseOfOtherTextThrows() {
            assertThrows(IllegalArgumentException.class, () -> AmountEntity.parse("many"));
        }
    }

    /** Cases for {@code compareTo()}. */
    @Nested
    @DisplayName("Method compareTo() behaves correctly")
    class CompareTo {
        /** Fractions sort by their size. */
        @Test
        void compareToOrdersFractions() {
            assertTrue(AmountEntity.of(1, 3).compareTo(AmountEntity.of(1, 2)) < 0);
        }
    }
}
