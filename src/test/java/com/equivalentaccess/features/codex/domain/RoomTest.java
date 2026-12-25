package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Room}. */
class RoomTest {
    @Nested
    @DisplayName("Method onCursor() behaves correctly")
    class OnCursor {
        @Test
        void onCursorOfAnEmptyHandTakesAWholeStack() {
            assertEquals(64, Room.onCursor(true, false, 0, 64));
        }

        @Test
        void onCursorOfTheSameItemTakesTheRestOfTheStack() {
            assertEquals(4, Room.onCursor(false, true, 60, 64));
            assertEquals(0, Room.onCursor(false, true, 70, 64));
        }

        @Test
        void onCursorOfAnotherItemTakesNothing() {
            assertEquals(0, Room.onCursor(false, false, 1, 64));
        }
    }
}
