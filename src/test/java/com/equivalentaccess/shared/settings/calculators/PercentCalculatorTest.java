package com.equivalentaccess.shared.settings.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PercentCalculator}. */
class PercentCalculatorTest {
    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** None, all and double. */
        @Test
        void ofWithZeroHundredAndTwoHundredScalesTheAmount() {
            assertEquals(0, PercentCalculator.of(250, 0));
            assertEquals(250, PercentCalculator.of(250, 100));
            assertEquals(500, PercentCalculator.of(250, 200));
        }

        /** A fraction of a coin is dropped. */
        @Test
        void ofWithAFractionRoundsDown() {
            assertEquals(12, PercentCalculator.of(25, 50));
        }

        /** An amount too large to scale stops at the largest number. */
        @Test
        void ofWithAHugeAmountStopsAtTheLargestNumber() {
            assertEquals(Long.MAX_VALUE, PercentCalculator.of(Long.MAX_VALUE, 1000));
            assertEquals(Long.MAX_VALUE, PercentCalculator.of(Long.MAX_VALUE, 100));
        }
    }
}
