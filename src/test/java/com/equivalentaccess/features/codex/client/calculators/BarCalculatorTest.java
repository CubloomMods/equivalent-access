package com.equivalentaccess.features.codex.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BarCalculator}. */
class BarCalculatorTest {
    /** Cases for {@code filled()}. */
    @Nested
    @DisplayName("Method filled() behaves correctly")
    class Filled {
        /** A share of the width. */
        @Test
        void filledTakesTheShare() {
            assertEquals(50, BarCalculator.filled(5, 10, 100));
        }

        /** Nothing done, or nothing to do, fills nothing. */
        @Test
        void filledOfNothingIsEmpty() {
            assertEquals(0, BarCalculator.filled(0, 10, 100));
            assertEquals(0, BarCalculator.filled(5, 0, 100));
        }

        /** A full bar means done, so almost done stops a pixel short. */
        @Test
        void filledShowsFullOnlyWhenDone() {
            assertEquals(100, BarCalculator.filled(12, 10, 100));
            assertEquals(99, BarCalculator.filled(999, 1000, 100));
            assertEquals(1, BarCalculator.filled(1, 1000, 100));
        }
    }
}
