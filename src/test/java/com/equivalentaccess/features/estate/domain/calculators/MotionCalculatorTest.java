package com.equivalentaccess.features.estate.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link MotionCalculator}. */
class MotionCalculatorTest {
    /** Cases for {@code between()}. */
    @Nested
    @DisplayName("Method between() behaves correctly")
    class BetweenCalls {
        /** A counting number stays between its ends. */
        @Test
        void betweenCountsFromOneToTheOther() {
            assertEquals(100, MotionCalculator.between(100, 200, 0));
            assertEquals(150, MotionCalculator.between(100, 200, 0.5f));
            assertEquals(100, MotionCalculator.between(100, 200, -1));
        }

        /** The end is exact, however large. */
        @Test
        void betweenEndsExactly() {
            assertEquals(Long.MAX_VALUE - 3, MotionCalculator.between(1, Long.MAX_VALUE - 3, 1));
        }
    }

    /** Cases for {@code progress()}. */
    @Nested
    @DisplayName("Method progress() behaves correctly")
    class ProgressCalls {
        /** Parts of a tick count, so motion is smooth between ticks. */
        @Test
        void progressGrowsWithTime() {
            assertEquals(0.25f, MotionCalculator.progress(10, 12.5f, 10));
        }

        /** Before the start and after the end it rests. */
        @Test
        void progressStaysWithinItsEnds() {
            assertEquals(0f, MotionCalculator.progress(10, 5, 10));
            assertEquals(1f, MotionCalculator.progress(10, 99, 10));
        }

        /** Nothing to animate is already done. */
        @Test
        void progressWithoutADurationIsDone() {
            assertEquals(1f, MotionCalculator.progress(10, 10, 0));
        }
    }
}
