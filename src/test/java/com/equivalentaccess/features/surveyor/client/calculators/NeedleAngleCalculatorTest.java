package com.equivalentaccess.features.surveyor.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link NeedleAngleCalculator}. */
class NeedleAngleCalculatorTest {
    /** Cases for {@code toward()}. */
    @Nested
    @DisplayName("Method toward() behaves correctly")
    class Toward {
        /** Facing south, a spot to the south is straight ahead. */
        @Test
        void towardPointsUpForASpotAhead() {
            assertEquals(0f, NeedleAngleCalculator.toward(0.5, 0.5, 0f, 0, 100), 0.01f);
        }

        /** Facing south, west is on the right. */
        @Test
        void towardPointsRightForASpotOnTheRight() {
            assertEquals(90f, NeedleAngleCalculator.toward(0.5, 0.5, 0f, -100, 0), 0.01f);
        }

        /** Turning around turns the needle the other way. */
        @Test
        void towardFollowsTheViewersYaw() {
            assertEquals(180f, NeedleAngleCalculator.toward(0.5, 0.5, 180f, 0, 100), 0.01f);
        }
    }

    /** Cases for {@code wrap()}. */
    @Nested
    @DisplayName("Method wrap() behaves correctly")
    class Wrap {
        /** Angles stay within one turn. */
        @Test
        void wrapBringsAnyAngleIntoOneTurn() {
            assertEquals(350f, NeedleAngleCalculator.wrap(-10f), 0.01f);
            assertEquals(10f, NeedleAngleCalculator.wrap(730f), 0.01f);
        }

        /** A turn just short of zero is zero, never a full turn. */
        @Test
        void wrapNeverReturnsAFullTurn() {
            assertEquals(0f, NeedleAngleCalculator.wrap(-0.000001f));
        }
    }
}
