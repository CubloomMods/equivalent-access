package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ScrollbarCalculator}. */
class ScrollbarCalculatorTest {
    /** Cases for {@code thumbHeight()}. */
    @Nested
    @DisplayName("Method thumbHeight() behaves correctly")
    class ThumbHeight {
        /** The thumb is as long as the share of rows shown. */
        @Test
        void thumbHeightIsTheVisibleShare() {
            assertEquals(45, ScrollbarCalculator.thumbHeight(90, 10, 5, 8));
        }

        /** A list that fits gives a thumb as long as the track. */
        @Test
        void thumbHeightFillsTheTrackWhenEverythingShows() {
            assertEquals(90, ScrollbarCalculator.thumbHeight(90, 3, 5, 8));
        }

        /** A very long list still leaves a thumb to grab. */
        @Test
        void thumbHeightNeverDropsBelowTheSmallest() {
            assertEquals(8, ScrollbarCalculator.thumbHeight(90, 1_000, 5, 8));
        }
    }

    /** Cases for {@code thumbTop()}. */
    @Nested
    @DisplayName("Method thumbTop() behaves correctly")
    class ThumbTop {
        /** The thumb meets both ends of the track. */
        @Test
        void thumbTopRunsFromTheTopToTheBottom() {
            assertEquals(0, ScrollbarCalculator.thumbTop(90, 30, 0, 6));
            assertEquals(60, ScrollbarCalculator.thumbTop(90, 30, 6, 6));
            assertEquals(0, ScrollbarCalculator.thumbTop(90, 90, 0, 0));
        }
    }

    /** Cases for {@code rowAt()}. */
    @Nested
    @DisplayName("Method rowAt() behaves correctly")
    class RowAt {
        /** Dragging picks the row under the thumb's middle. */
        @Test
        void rowAtFollowsTheDrag() {
            assertEquals(0, ScrollbarCalculator.rowAt(15, 90, 30, 6));
            assertEquals(3, ScrollbarCalculator.rowAt(45, 90, 30, 6));
            assertEquals(6, ScrollbarCalculator.rowAt(75, 90, 30, 6));
        }

        /** Dragging past an end stays on the first or last row. */
        @Test
        void rowAtStaysInsideTheRows() {
            assertEquals(0, ScrollbarCalculator.rowAt(-50, 90, 30, 6));
            assertEquals(6, ScrollbarCalculator.rowAt(500, 90, 30, 6));
            assertEquals(0, ScrollbarCalculator.rowAt(45, 90, 90, 6));
        }
    }
}
