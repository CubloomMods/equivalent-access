package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class NewItemsTest {
    private final NewItems items = new NewItems();

    @Nested
    @DisplayName("Method receive() behaves correctly")
    class Receive {
        @Test
        void receiveOfTheFirstCatalogMarksNothing() {
            items.receive(List.of("a:a"));

            assertFalse(items.isNew("a:a"));
        }

        @Test
        void receiveOfALaterItemMarksIt() {
            items.receive(List.of());
            items.receive(List.of("a:a"));
            items.receive(List.of("a:a"));

            assertTrue(items.isNew("a:a"));
        }
    }

    @Nested
    @DisplayName("Method seen() behaves correctly")
    class Seen {
        @Test
        void seenEndsTheMarkForGood() {
            items.receive(List.of());
            items.receive(List.of("a:a"));
            items.seen("a:a");
            items.receive(List.of("a:a"));

            assertFalse(items.isNew("a:a"));
        }
    }

    @Nested
    @DisplayName("Method reset() behaves correctly")
    class Reset {
        @Test
        void resetStartsAgainWithNothingNew() {
            items.receive(List.of());
            items.receive(List.of("a:a"));
            items.reset();
            items.receive(List.of("a:a", "a:b"));

            assertFalse(items.isNew("a:a"));
            assertFalse(items.isNew("a:b"));
        }
    }
}
