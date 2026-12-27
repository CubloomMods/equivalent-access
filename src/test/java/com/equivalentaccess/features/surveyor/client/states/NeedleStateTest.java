package com.equivalentaccess.features.surveyor.client.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.calculators.NeedleAngleCalculator;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link NeedleState}. */
class NeedleStateTest {
    /** A needle whose chance is fixed. */
    private static NeedleState needle(float start) {
        return new NeedleState(start, new Random(7));
    }

    /** Cases for {@code toward()}. */
    @Nested
    @DisplayName("Method toward() behaves correctly")
    class Toward {
        /** The needle settles on its target. */
        @Test
        void towardSettlesOnTheTarget() {
            NeedleState needle = needle(180f);
            float angle = 0;
            for (int tick = 0; tick < 200; tick++) angle = needle.toward(40f, tick);

            assertEquals(40f, angle, 0.5f);
        }

        /** It goes the short way, across the top. */
        @Test
        void towardTurnsTheShortWay() {
            float angle = needle(350f).toward(10f, 1);

            assertTrue(angle > 350f && angle < 360f);
        }

        /** Frames within one tick do not move it. */
        @Test
        void towardMovesOnceATick() {
            NeedleState needle = needle(0f);
            float first = needle.toward(90f, 5);

            assertEquals(first, needle.toward(90f, 5));
        }
    }

    /** Cases for {@code search()}. */
    @Nested
    @DisplayName("Method search() behaves correctly")
    class Search {
        /** The angles of a search of this many ticks. */
        private List<Float> angles(NeedleState needle, int ticks) {
            List<Float> angles = new ArrayList<>();
            for (int tick = 1; tick <= ticks; tick++) angles.add(needle.search(tick));
            return angles;
        }

        /** How many ticks of a search were not a plain spin step. */
        private long wiggling(List<Float> angles) {
            long count = 0;
            for (int i = 1; i < angles.size(); i++) {
                float turn = NeedleAngleCalculator.wrap(angles.get(i) - angles.get(i - 1));
                if (Math.abs(turn - Constants.Compass.SPIN_DEGREES) > 0.01f) count++;
            }
            return count;
        }

        /** It spins a while before it first wiggles. */
        @Test
        void searchSpinsPlainlyAtFirst() {
            assertEquals(0, wiggling(angles(needle(0f), Constants.Compass.SPIN_LEAST)));
        }

        /** A long search both spins and wiggles. */
        @Test
        void searchWigglesNowAndThen() {
            long wiggled = wiggling(angles(needle(0f), 200));

            assertTrue(wiggled > 20 && wiggled < 150);
        }

        /** Where it wiggles is chance. */
        @Test
        void searchWigglesElsewhereWithAnotherSeed() {
            assertNotEquals(
                    angles(new NeedleState(0f, new Random(1)), 100),
                    angles(new NeedleState(0f, new Random(2)), 100));
        }
    }

    /** Cases for {@code flick()}. */
    @Nested
    @DisplayName("Method flick() behaves correctly")
    class Flick {
        /** A flicked needle swings past its rest and still settles there. */
        @Test
        void flickSwingsThenSettles() {
            NeedleState needle = needle(180f);
            needle.flick();

            assertTrue(needle.toward(180f, 1) > 195f);
            float angle = 0;
            for (int tick = 2; tick < 200; tick++) angle = needle.toward(180f, tick);
            assertEquals(180f, angle, 0.5f);
        }
    }
}
