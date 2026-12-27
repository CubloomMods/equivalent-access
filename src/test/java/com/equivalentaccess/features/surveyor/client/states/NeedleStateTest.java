package com.equivalentaccess.features.surveyor.client.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link NeedleState}. */
class NeedleStateTest {
    /** Cases for {@code toward()}. */
    @Nested
    @DisplayName("Method toward() behaves correctly")
    class Toward {
        /** The needle settles on its target. */
        @Test
        void towardSettlesOnTheTarget() {
            NeedleState needle = new NeedleState(180f);
            float angle = 0;
            for (int tick = 0; tick < 200; tick++) angle = needle.toward(40f, tick);

            assertEquals(40f, angle, 0.5f);
        }

        /** It goes the short way, across the top. */
        @Test
        void towardTurnsTheShortWay() {
            float angle = new NeedleState(350f).toward(10f, 1);

            assertTrue(angle > 350f && angle < 360f);
        }

        /** Frames within one tick do not move it. */
        @Test
        void towardMovesOnceATick() {
            NeedleState needle = new NeedleState(0f);
            float first = needle.toward(90f, 5);

            assertEquals(first, needle.toward(90f, 5));
        }
    }

    /** Cases for {@code spin()}. */
    @Nested
    @DisplayName("Method spin() behaves correctly")
    class Spin {
        /** A searching needle turns a fixed step each tick. */
        @Test
        void spinTurnsOneStepATick() {
            NeedleState needle = new NeedleState(0f);

            assertEquals(Constants.Compass.SPIN_DEGREES, needle.spin(1), 0.01f);
            assertEquals(Constants.Compass.SPIN_DEGREES * 2, needle.spin(2), 0.01f);
        }
    }
}
