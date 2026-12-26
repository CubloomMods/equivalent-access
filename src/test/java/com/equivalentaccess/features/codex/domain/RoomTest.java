package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Room}. */
class RoomTest {
    /** Cases for {@code onCursor()}. */
    @Nested
    @DisplayName("Method onCursor() behaves correctly")
    class OnCursor {
        /** An empty cursor can take a full stack. */
        @Test
        void onCursorOfAnEmptyHandTakesAWholeStack() {
            assertEquals(64, Room.onCursor(true, false, 0, 64));
        }

        /** A cursor with the same item takes what still fits, never less than nothing. */
        @Test
        void onCursorOfTheSameItemTakesTheRestOfTheStack() {
            assertEquals(4, Room.onCursor(false, true, 60, 64));
            assertEquals(0, Room.onCursor(false, true, 70, 64));
        }

        /** A cursor holding something else takes nothing. */
        @Test
        void onCursorOfAnotherItemTakesNothing() {
            assertEquals(0, Room.onCursor(false, false, 1, 64));
        }
    }
}
