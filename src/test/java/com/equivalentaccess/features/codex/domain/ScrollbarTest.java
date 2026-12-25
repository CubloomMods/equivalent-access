package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class ScrollbarTest {
    @Nested
    @DisplayName("Method thumbHeight() behaves correctly")
    class ThumbHeight {
        @Test
        void thumbHeightIsTheVisibleShare() {
            assertEquals(45, Scrollbar.thumbHeight(90, 10, 5, 8));
        }

        @Test
        void thumbHeightFillsTheTrackWhenEverythingShows() {
            assertEquals(90, Scrollbar.thumbHeight(90, 3, 5, 8));
        }

        @Test
        void thumbHeightNeverDropsBelowTheSmallest() {
            assertEquals(8, Scrollbar.thumbHeight(90, 1_000, 5, 8));
        }
    }

    @Nested
    @DisplayName("Method thumbTop() behaves correctly")
    class ThumbTop {
        @Test
        void thumbTopRunsFromTheTopToTheBottom() {
            assertEquals(0, Scrollbar.thumbTop(90, 30, 0, 6));
            assertEquals(60, Scrollbar.thumbTop(90, 30, 6, 6));
            assertEquals(0, Scrollbar.thumbTop(90, 90, 0, 0));
        }
    }

    @Nested
    @DisplayName("Method rowAt() behaves correctly")
    class RowAt {
        @Test
        void rowAtFollowsTheDrag() {
            assertEquals(0, Scrollbar.rowAt(15, 90, 30, 6));
            assertEquals(3, Scrollbar.rowAt(45, 90, 30, 6));
            assertEquals(6, Scrollbar.rowAt(75, 90, 30, 6));
        }

        @Test
        void rowAtStaysInsideTheRows() {
            assertEquals(0, Scrollbar.rowAt(-50, 90, 30, 6));
            assertEquals(6, Scrollbar.rowAt(500, 90, 30, 6));
            assertEquals(0, Scrollbar.rowAt(45, 90, 90, 6));
        }
    }
}
