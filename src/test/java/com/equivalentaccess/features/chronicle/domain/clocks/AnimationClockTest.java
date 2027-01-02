package com.equivalentaccess.features.chronicle.domain.clocks;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.codex.domain.calculators.MotionCalculator;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link AnimationClock}. */
class AnimationClockTest {
    /** A time that only the test moves. */
    private final AtomicLong millis = new AtomicLong(5_000);

    /** Counts from that time. */
    private final AnimationClock clock = new AnimationClock(millis::get);

    /** Cases for {@code ticks()}. */
    @Nested
    @DisplayName("Method ticks() behaves correctly")
    class TicksCalls {
        /** Twenty ticks a second, from when the clock was made. */
        @Test
        void ticksCountsFiftyMillisecondsEach() {
            millis.set(6_025);

            assertEquals(20.5f, clock.ticks());
        }

        /** An animation started before a long pause is over after it. */
        @Test
        void ticksKeepsRunningBetweenWindows() {
            float startedAt = clock.ticks();
            millis.addAndGet(60_000);

            assertEquals(1f, MotionCalculator.progress(startedAt, clock.ticks(), 24));
        }
    }
}
