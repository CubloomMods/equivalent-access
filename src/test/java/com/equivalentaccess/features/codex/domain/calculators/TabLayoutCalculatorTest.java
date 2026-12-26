package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link TabLayoutCalculator}. */
class TabLayoutCalculatorTest {

    /** Cases for {@code tabWidthFor()}. */
    @Nested
    @DisplayName("Method tabWidthFor() behaves correctly")
    class TabWidthForCalls {
        /** Few tabs keep their full width. */
        @Test
        void tabWidthForKeepsFullWidthForFewTabs() {
            assertEquals(Constants.Codex.TAB_WIDTH, TabLayoutCalculator.tabWidthFor(262, 3));
        }

        /** Many tabs shrink to fit the window. */
        @Test
        void tabWidthForShrinksManyTabs() {
            assertEquals(65, TabLayoutCalculator.tabWidthFor(262, 4));
            assertEquals(52, TabLayoutCalculator.tabWidthFor(262, 5));
        }

        /** All tabs always fit inside the window. */
        @Test
        void tabWidthForNeverOverflowsTheWindow() {
            for (int tabs = 1; tabs <= 12; tabs++)
                assertTrue(
                        TabLayoutCalculator.tabWidthFor(262, tabs) * tabs <= 262, "tabs " + tabs);
        }

        /** No tabs does not divide by zero. */
        @Test
        void tabWidthForHandlesNoTabs() {
            assertEquals(Constants.Codex.TAB_WIDTH, TabLayoutCalculator.tabWidthFor(262, 0));
        }
    }
}
