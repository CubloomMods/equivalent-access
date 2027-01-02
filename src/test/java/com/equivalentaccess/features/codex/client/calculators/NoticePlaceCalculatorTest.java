package com.equivalentaccess.features.codex.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link NoticePlaceCalculator}. */
class NoticePlaceCalculatorTest {
    /** Cases for {@code left()}. */
    @Nested
    @DisplayName("Method left() behaves correctly")
    class Left {
        /** In open space the tag is centred on the mouse. */
        @Test
        void leftCentresTheTagOnTheMouse() {
            assertEquals(80, NoticePlaceCalculator.left(100, 40, 300, 2));
        }

        /** Near either side it stays on the screen. */
        @Test
        void leftKeepsTheTagOnTheScreen() {
            assertEquals(2, NoticePlaceCalculator.left(5, 40, 300, 2));
            assertEquals(258, NoticePlaceCalculator.left(299, 40, 300, 2));
        }

        /** A tag wider than the screen starts at the left edge. */
        @Test
        void leftOfATagWiderThanTheScreenIsTheEdge() {
            assertEquals(2, NoticePlaceCalculator.left(100, 400, 300, 2));
        }
    }

    /** Cases for {@code top()}. */
    @Nested
    @DisplayName("Method top() behaves correctly")
    class Top {
        /** The tag goes above the mouse while it fits there. */
        @Test
        void topPutsTheTagAboveTheMouse() {
            assertEquals(78, NoticePlaceCalculator.top(100, 16, 6, 2));
            assertEquals(2, NoticePlaceCalculator.top(24, 16, 6, 2));
        }

        /** At the top of the screen it goes below the mouse instead. */
        @Test
        void topPutsTheTagBelowWhereThereIsNoRoomAbove() {
            assertEquals(29, NoticePlaceCalculator.top(23, 16, 6, 2));
        }
    }
}
