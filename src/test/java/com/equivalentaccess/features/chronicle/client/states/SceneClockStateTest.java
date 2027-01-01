package com.equivalentaccess.features.chronicle.client.states;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SceneClockState}. */
class SceneClockStateTest {
    /** Cases for {@code ticks()}. */
    @Nested
    @DisplayName("Method ticks() behaves correctly")
    class Ticks {
        /** Time counts from when a thing took over, and starts again for the next. */
        @Test
        void ticksCountsFromWhenTheThingAppeared() {
            SceneClockState clock = new SceneClockState();
            assertEquals(0, clock.ticks("farm:1", 1000));
            assertEquals(10, clock.ticks("farm:1", 1500));
            assertEquals(0, clock.ticks("farm:2", 1600));
        }

        /** Coming back to the same page starts it again. */
        @Test
        void ticksStartsAgainAfterForget() {
            SceneClockState clock = new SceneClockState();
            clock.ticks("farm:1", 1000);
            clock.forget();
            assertEquals(0, clock.ticks("farm:1", 9000));
        }
    }
}
