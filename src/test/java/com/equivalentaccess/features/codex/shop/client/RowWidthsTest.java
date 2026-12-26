package com.equivalentaccess.features.codex.shop.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RowWidths}. */
class RowWidthsTest {
    /** Cases for {@code button()}. */
    @Nested
    @DisplayName("Method button() behaves correctly")
    class ButtonWidth {
        /** A locked row's button shrinks to a padlock. */
        @Test
        void buttonOfALockedRowIsOnlyWideEnoughForAPadlock() {
            assertEquals(20, RowWidths.button(true));
            assertEquals(64, RowWidths.button(false));
        }
    }

    /** Cases for {@code text()}. */
    @Nested
    @DisplayName("Method text() behaves correctly")
    class TextWidth {
        /** The text of a locked row takes the freed width. */
        @Test
        void textOfALockedRowGetsTheRoomTheButtonGaveUp() {
            assertEquals(75, RowWidths.text(180, false));
            assertEquals(119, RowWidths.text(180, true));
        }
    }
}
