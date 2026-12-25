package com.equivalentaccess.shared.money;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class CopperTest {
    @Nested
    @DisplayName("Class Copper behaves correctly")
    class Amounts {
        @Test
        void copperKeepsAFractionInItsLowestTerms() {
            assertEquals(Copper.of(1, 2), Copper.of(3, 6));
        }

        @Test
        void copperBelowZeroIsRejected() {
            assertThrows(IllegalArgumentException.class, () -> Copper.of(-1));
            assertThrows(IllegalArgumentException.class, () -> Copper.of(1, 0));
        }
    }

    @Nested
    @DisplayName("Method roundedUp() behaves correctly")
    class RoundedUp {
        @Test
        void roundedUpOfAFractionIsTheNextCopper() {
            assertEquals(1, Copper.of(3, 8).roundedUp());
            assertEquals(32, Copper.of(1, 2).times(64).roundedUp());
        }

        @Test
        void roundedUpOfTooMuchStaysAtTheLargestLong() {
            assertEquals(Long.MAX_VALUE, Copper.of(Long.MAX_VALUE).times(2).roundedUp());
        }
    }

    @Nested
    @DisplayName("Method countIn() behaves correctly")
    class CountIn {
        @Test
        void countInABalanceCountsHowManyItPays() {
            assertEquals(5, Copper.of(1, 2).countIn(2) + 1);
            assertEquals(2, Copper.of(3, 2).countIn(4));
        }

        @Test
        void countInOfNothingIsZero() {
            assertEquals(0, Copper.ZERO.countIn(100));
            assertEquals(0, Copper.of(1).countIn(0));
        }
    }

    @Nested
    @DisplayName("Method minus() behaves correctly")
    class Minus {
        @Test
        void minusOfMoreThanThereIsLeavesNothing() {
            assertEquals(Copper.ZERO, Copper.of(1).minus(Copper.of(2)));
            assertEquals(Copper.of(1, 2), Copper.of(1).minus(Copper.of(1, 2)));
        }
    }

    @Nested
    @DisplayName("Method parse() behaves correctly")
    class Parse {
        @Test
        void parseReadsWhatIsWritten() {
            assertEquals(Copper.of(3, 8), Copper.parse(Copper.of(3, 8).toString()));
            assertEquals(Copper.of(7), Copper.parse("7"));
        }

        @Test
        void parseOfOtherTextThrows() {
            assertThrows(IllegalArgumentException.class, () -> Copper.parse("many"));
        }
    }

    @Nested
    @DisplayName("Method compareTo() behaves correctly")
    class CompareTo {
        @Test
        void compareToOrdersFractions() {
            assertTrue(Copper.of(1, 3).compareTo(Copper.of(1, 2)) < 0);
        }
    }
}
