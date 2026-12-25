package com.equivalentaccess.features.shop.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class RowWidthsTest {
    @Nested
    @DisplayName("Method button() behaves correctly")
    class ButtonWidth {
        @Test
        void buttonOfALockedRowIsOnlyWideEnoughForAPadlock() {
            assertEquals(20, RowWidths.button(true));
            assertEquals(64, RowWidths.button(false));
        }
    }

    @Nested
    @DisplayName("Method text() behaves correctly")
    class TextWidth {
        @Test
        void textOfALockedRowGetsTheRoomTheButtonGaveUp() {
            assertEquals(75, RowWidths.text(180, false));
            assertEquals(119, RowWidths.text(180, true));
        }
    }
}
