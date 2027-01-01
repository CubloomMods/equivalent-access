package com.equivalentaccess.features.chronicle.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.chronicle.client.states.FrameState;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SceneFrameCalculator}. */
class SceneFrameCalculatorTest {
    /** Cases for {@code at()}. */
    @Nested
    @DisplayName("Method at() behaves correctly")
    class At {
        /** Each frame for its own time, then round again from the first. */
        @Test
        void atGoesThroughTheFramesAndBack() {
            List<FrameState> steps = List.of(new FrameState(0, 2), new FrameState(1, 3));
            assertEquals(0, SceneFrameCalculator.at(steps, 0));
            assertEquals(0, SceneFrameCalculator.at(steps, 1));
            assertEquals(1, SceneFrameCalculator.at(steps, 2));
            assertEquals(1, SceneFrameCalculator.at(steps, 4));
            assertEquals(0, SceneFrameCalculator.at(steps, 5));
        }

        /** A still picture never moves. */
        @Test
        void atStaysOnAStillPicture() {
            assertEquals(0, SceneFrameCalculator.at(List.of(), 99));
        }
    }
}
