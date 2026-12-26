package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Motion}. */
class MotionTest {
    /** Cases for {@code progress()}. */
    @Nested
    @DisplayName("Method progress() behaves correctly")
    class ProgressCalls {
        /** Parts of a tick count, so motion is smooth between ticks. */
        @Test
        void progressGrowsWithTime() {
            assertEquals(0.25f, Motion.progress(10, 12.5f, 10));
        }

        /** Before the start and after the end it rests. */
        @Test
        void progressStaysWithinItsEnds() {
            assertEquals(0f, Motion.progress(10, 5, 10));
            assertEquals(1f, Motion.progress(10, 99, 10));
        }

        /** Nothing to animate is already done. */
        @Test
        void progressWithoutADurationIsDone() {
            assertEquals(1f, Motion.progress(10, 10, 0));
        }
    }
}
