package com.equivalentaccess.features.surveyor.client.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import java.util.List;
import java.util.Optional;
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

            assertEquals(Optional.empty(), state.click(sign, true));
            assertTrue(state.asking("a"));
            assertEquals(Optional.of(Enums.CompassAction.BUY), state.click(sign, true));
            assertFalse(state.asking("a"));
        }

        /** Clicking elsewhere drops the pending purchase. */
        @Test
        void clickOnAnotherSignForgetsThePurchase() {
            state.click(row("a", Enums.CompassStanding.FOR_SALE), true);
            state.click(row("b", Enums.CompassStanding.FOR_SALE), true);

            assertFalse(state.asking("a"));
        }

        /** Without room a stored compass stays; returning and buying need none. */
        @Test
        void clickTakesNothingWithoutRoom() {
            assertEquals(
                    Optional.empty(), state.click(row("a", Enums.CompassStanding.STORED), false));
            assertEquals(
                    Optional.of(Enums.CompassAction.RETURN),
                    state.click(row("a", Enums.CompassStanding.CARRIED), false));

            CompassRowEntity sign = row("b", Enums.CompassStanding.FOR_SALE);
            state.click(sign, false);

            assertEquals(Optional.of(Enums.CompassAction.BUY), state.click(sign, false));
        }

        /** An owned compass moves at once. */
        @Test
        void clickTakesOrReturnsAnOwnedCompass() {
            assertEquals(
                    Optional.of(Enums.CompassAction.TAKE),
                    state.click(row("a", Enums.CompassStanding.STORED), true));
            assertEquals(
                    Optional.of(Enums.CompassAction.RETURN),
                    state.click(row("a", Enums.CompassStanding.CARRIED), true));
        }
    }

    /** Cases for the pickers. */
    @Nested
    @DisplayName("Class CompassPageState behaves correctly")
    class Pickers {
        /** A button clicked again closes its list. */
        @Test
        void togglePickerOpensOneListAtATime() {
            state.togglePicker(Enums.Picker.SOURCE);
            state.togglePicker(Enums.Picker.DIMENSION);
            assertEquals(Optional.of(Enums.Picker.DIMENSION), state.picker());

            state.togglePicker(Enums.Picker.DIMENSION);
            assertEquals(Optional.empty(), state.picker());
        }

        /** A new list starts with no search, at its top. */
        @Test
        void togglePickerForgetsTheLastSearch() {
            state.togglePicker(Enums.Picker.SOURCE);
            state.findChoice("a");
            state.scrollPickerBy(2, 5);
            state.togglePicker(Enums.Picker.DIMENSION);

            assertEquals("", state.pickerQuery());
            assertEquals(0, state.pickerScroll());
        }

        /** A dimension the new source has nothing in is dropped. */
        @Test
        void pickModKeepsOnlyADimensionItOffers() {
            state.pickDimension(Optional.of("x:over"));
            state.pickMod(Optional.of("m"), List.of("x:over"));
            assertEquals(Optional.of("x:over"), state.dimension());

            state.pickMod(Optional.of("n"), List.of("x:nether"));
            assertEquals(Optional.empty(), state.dimension());
            assertEquals(Optional.of("n"), state.mod());
        }

        /** The player's list keeps the filters. */
        @Test
        void toggleYoursKeepsWhatWasPicked() {
            state.pickDimension(Optional.of("x:over"));
            state.toggleYours();

            assertTrue(state.yours());
            assertEquals(Optional.of("x:over"), state.dimension());
        }

        /** A pick leaves an open page. */
        @Test
        void openShowsAPageUntilBackOrAPick() {
            state.open("a");
            assertEquals(Optional.of("a"), state.opened());

            state.back();
            assertEquals(Optional.empty(), state.opened());

            state.open("a");
            state.pickDimension(Optional.empty());
            assertEquals(Optional.empty(), state.opened());
        }

        /** Only one category is open. */
        @Test
        void toggleGroupClosesTheOther() {
            assertEquals(Optional.empty(), state.openGroup());

            state.toggleGroup("ruins");
            state.toggleGroup("villages");
            assertEquals(Optional.of("villages"), state.openGroup());

            state.toggleGroup("villages");
            assertEquals(Optional.empty(), state.openGroup());
        }

        /** A pick or a new search starts at the top with no purchase pending. */
        @Test
        void pickAndSearchRestartTheList() {
            state.togglePicker(Enums.Picker.DIMENSION);
            state.scrollBy(2, 5);
            state.click(row("a", Enums.CompassStanding.FOR_SALE), true);
            state.pickDimension(Optional.empty());

            assertEquals(Optional.empty(), state.picker());
            assertEquals(0, state.scroll());
            assertFalse(state.asking("a"));

            state.scrollBy(2, 5);
            state.search("x");

            assertEquals(0, state.scroll());
        }

        /** Typing narrows a list from its top; the same words leave it where it was. */
        @Test
        void findChoiceGoesToTheTopOnlyForNewWords() {
            state.findChoice("a");
            state.scrollPickerBy(9, 4);
            state.findChoice("a");
            assertEquals(4, state.pickerScroll());

            state.findChoice("ab");
            assertEquals(0, state.pickerScroll());
        }

        /** A click outside closes the list and leaves the picks. */
        @Test
        void closePickerKeepsThePicks() {
            state.pickMod(Optional.of("m"), List.of());
            state.togglePicker(Enums.Picker.SOURCE);
            state.closePicker();

            assertEquals(Optional.empty(), state.picker());
            assertEquals(Optional.of("m"), state.mod());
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
