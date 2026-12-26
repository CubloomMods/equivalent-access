package com.equivalentaccess.features.codex.domain.states;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link NewItemsState}. */
class NewItemsStateTest {
    /** What is new since the first catalogue. */
    private final NewItemsState items = new NewItemsState();

    /** Cases for {@code receive()}. */
    @Nested
    @DisplayName("Method receive() behaves correctly")
    class Receive {
        /** Nothing is new the first time a catalogue arrives. */
        @Test
        void receiveOfTheFirstCatalogMarksNothing() {
            items.receive(List.of("a:a"));

            assertFalse(items.isNew("a:a"));
        }

        /** An item that appears later is marked. */
        @Test
        void receiveOfALaterItemMarksIt() {
            items.receive(List.of());
            items.receive(List.of("a:a"));
            items.receive(List.of("a:a"));

            assertTrue(items.isNew("a:a"));
        }
    }

    /** Cases for {@code seen()}. */
    @Nested
    @DisplayName("Method seen() behaves correctly")
    class Seen {
        /** Once looked at, an item is not marked again. */
        @Test
        void seenEndsTheMarkForGood() {
            items.receive(List.of());
            items.receive(List.of("a:a"));
            items.seen("a:a");
            items.receive(List.of("a:a"));

            assertFalse(items.isNew("a:a"));
        }
    }

    /** Cases for {@code reset()}. */
    @Nested
    @DisplayName("Method reset() behaves correctly")
    class Reset {
        /** After a reset, the next catalogue counts as the first. */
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
