package com.equivalentaccess.features.surveyor.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PickerLayoutCalculator}. */
class PickerLayoutCalculatorTest {
    /** Cases for {@code layout()}. */
    @Nested
    @DisplayName("Method layout() behaves correctly")
    class Layout {
        /** A short list is as tall as its choices and has no search box. */
        @Test
        void layoutFitsAShortList() {
            var three = PickerLayoutCalculator.layout(Enums.Picker.SOURCE, 3, "");

            assertFalse(three.search());
            assertEquals(6 + 3 * Constants.Compass.CHOICE_HEIGHT, three.height());
            assertEquals(Constants.Compass.SOURCE_X, three.left());
        }

        /** A long or narrowed list keeps its search box, and never grows past what is shown. */
        @Test
        void layoutKeepsTheSearchBoxOfALongOrNarrowedList() {
            var many = PickerLayoutCalculator.layout(Enums.Picker.SOURCE, 40, "");

            assertTrue(many.search());
            assertEquals(
                    24 + Constants.Compass.CHOICES_SHOWN * Constants.Compass.CHOICE_HEIGHT,
                    many.height());
            assertTrue(PickerLayoutCalculator.layout(Enums.Picker.SOURCE, 1, "a").search());
        }

        /** The second picker's list ends where its button does. */
        @Test
        void layoutEndsTheDimensionListAtItsButton() {
            var list = PickerLayoutCalculator.layout(Enums.Picker.DIMENSION, 2, "");

            assertEquals(
                    Constants.Compass.DIMENSION_X + Constants.Compass.BUTTON_WIDTH,
                    list.left() + list.width());
        }
    }
}
