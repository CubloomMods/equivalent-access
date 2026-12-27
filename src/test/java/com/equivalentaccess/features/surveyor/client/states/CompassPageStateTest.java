package com.equivalentaccess.features.surveyor.client.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CompassPageState}. */
class CompassPageStateTest {
    /** The choices under test. */
    private final CompassPageState state = new CompassPageState();

    /** A sign of this id and standing. */
    private static CompassRowEntity row(String id, Enums.CompassStanding standing) {
        return new CompassRowEntity(
                id, Optional.empty(), 1, "ruins", "m", List.of("x:over"), standing, false);
    }

    /** Cases for {@code click()}. */
    @Nested
    @DisplayName("Method click() behaves correctly")
    class Click {
        /** A purchase takes two clicks. */
        @Test
        void clickBuysOnTheSecondClick() {
            CompassRowEntity sign = row("a", Enums.CompassStanding.FOR_SALE);

            assertEquals(Optional.empty(), state.click(sign));
            assertTrue(state.asking("a"));
            assertEquals(Optional.of(Enums.CompassAction.BUY), state.click(sign));
            assertFalse(state.asking("a"));
        }

        /** Clicking elsewhere drops the pending purchase. */
        @Test
        void clickOnAnotherSignForgetsThePurchase() {
            state.click(row("a", Enums.CompassStanding.FOR_SALE));
            state.click(row("b", Enums.CompassStanding.FOR_SALE));

            assertFalse(state.asking("a"));
        }

        /** An owned compass moves at once. */
        @Test
        void clickTakesOrReturnsAnOwnedCompass() {
            assertEquals(
                    Optional.of(Enums.CompassAction.TAKE),
                    state.click(row("a", Enums.CompassStanding.STORED)));
            assertEquals(
                    Optional.of(Enums.CompassAction.RETURN),
                    state.click(row("a", Enums.CompassStanding.CARRIED)));
        }
    }

    /** Cases for {@code pickDimension()} and {@code pickYours()}. */
    @Nested
    @DisplayName("Class CompassPageState behaves correctly")
    class Ribbons {
        /** A lit ribbon clicked again goes out. */
        @Test
        void pickDimensionTwiceClearsIt() {
            state.pickDimension("x:over");
            state.pickDimension("x:over");

            assertEquals(Optional.empty(), state.dimension());
        }

        /** The player's list spans every dimension and mod. */
        @Test
        void pickYoursPutsOutTheOtherRibbons() {
            state.pickDimension("x:over");
            state.pickMod("m");
            state.pickYours();

            assertTrue(state.yours());
            assertEquals(Optional.empty(), state.dimension());
            assertEquals(Optional.empty(), state.mod());
        }

        /** A ribbon leaves an open page. */
        @Test
        void openShowsAPageUntilBackOrARibbon() {
            state.open("a");
            assertEquals(Optional.of("a"), state.opened());

            state.back();
            assertEquals(Optional.empty(), state.opened());

            state.open("a");
            state.pickMod("m");
            assertEquals(Optional.empty(), state.opened());
        }

        /** A heading folds and opens. */
        @Test
        void foldTogglesACategory() {
            state.fold("ruins");
            assertEquals(Set.of("ruins"), state.folded());

            state.fold("ruins");
            assertEquals(Set.of(), state.folded());
        }

        /** The list cannot be scrolled past either end. */
        @Test
        void scrollByStaysInRange() {
            state.scrollBy(9, 3);
            assertEquals(3, state.scroll());

            state.scrollBy(-9, 3);
            assertEquals(0, state.scroll());
        }
    }
}
