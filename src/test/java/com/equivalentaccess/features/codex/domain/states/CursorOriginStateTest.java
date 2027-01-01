package com.equivalentaccess.features.codex.domain.states;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CursorOriginState}. */
class CursorOriginStateTest {
    /** The state under test. */
    private final CursorOriginState origin = new CursorOriginState();

    /** Cases for {@code clicked()}. */
    @Nested
    @DisplayName("Method clicked() behaves correctly")
    class Clicked {
        /** Nothing is bought until a purchase says so. */
        @Test
        void clickedAfterAPickUpIsNotBought() {
            origin.clicked(false, false);

            assertFalse(origin.bought());
        }

        /** What is left of a bought stack partly put down is still bought. */
        @Test
        void clickedThatLeavesTheSameItemKeepsItBought() {
            origin.purchased();
            origin.clicked(false, true);

            assertTrue(origin.bought());
        }

        /** Putting it all down ends it, so that picking it up again can sell. */
        @Test
        void clickedThatEmptiesTheMouseForgetsThePurchase() {
            origin.purchased();
            origin.clicked(true, false);

            assertFalse(origin.bought());
        }

        /** Swapping it for another item ends it too. */
        @Test
        void clickedThatSwapsTheItemForgetsThePurchase() {
            origin.purchased();
            origin.clicked(false, false);

            assertFalse(origin.bought());
        }
    }
}
