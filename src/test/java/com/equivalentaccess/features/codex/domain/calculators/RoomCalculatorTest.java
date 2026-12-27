package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RoomCalculator}. */
class RoomCalculatorTest {
    /** Cases for {@code onCursor()}. */
    @Nested
    @DisplayName("Method onCursor() behaves correctly")
    class OnCursor {
        /** An empty cursor can take a full stack. */
        @Test
        void onCursorOfAnEmptyHandTakesAWholeStack() {
            assertEquals(64, RoomCalculator.onCursor(true, false, 0, 64));
        }

        /** A cursor with the same item takes what still fits, never less than nothing. */
        @Test
        void onCursorOfTheSameItemTakesTheRestOfTheStack() {
            assertEquals(4, RoomCalculator.onCursor(false, true, 60, 64));
            assertEquals(0, RoomCalculator.onCursor(false, true, 70, 64));
        }

        /** A cursor holding something else takes nothing. */
        @Test
        void onCursorOfAnotherItemTakesNothing() {
            assertEquals(0, RoomCalculator.onCursor(false, false, 1, 64));
        }
    }
}
