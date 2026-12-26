package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link Pages}. */
class PagesTest {
    /** Cases for {@code count()}. */
    @Nested
    @DisplayName("Method count() behaves correctly")
    class CountCalls {
        /** A tab without rows still shows one page. */
        @Test
        void countReturnsOnePageForNoRows() {
            assertEquals(1, Pages.count(0, 6));
        }

        /** A single row over starts a new page. */
        @Test
        void countRoundsUp() {
            assertEquals(2, Pages.count(7, 6));
        }
    }

    /** Cases for {@code clamp()}. */
    @Nested
    @DisplayName("Method clamp() behaves correctly")
    class ClampCalls {
        /** Rows can disappear while a later page is shown. */
        @Test
        void clampKeepsThePageInRange() {
            assertEquals(1, Pages.clamp(5, 7, 6));
            assertEquals(0, Pages.clamp(-1, 7, 6));
        }
    }

    /** Cases for {@code visible()}. */
    @Nested
    @DisplayName("Method visible() behaves correctly")
    class VisibleCalls {
        /** The last page is usually not full. */
        @Test
        void visibleReturnsTheRestOnTheLastPage() {
            assertEquals(List.of(3), Pages.visible(List.of(1, 2, 3), 1, 2));
        }
    }
}
