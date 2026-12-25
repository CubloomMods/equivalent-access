package com.equivalentaccess.shared.codex;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.CodexConstants;
import org.junit.jupiter.api.Test;

class TabLayoutTest {
    @Test
    void fewTabsKeepTheirFullWidth() {
        assertEquals(CodexConstants.TAB_WIDTH, TabLayout.tabWidthFor(262, 3));
    }

    @Test
    void manyTabsShrinkToFitTheWindow() {
        assertEquals(65, TabLayout.tabWidthFor(262, 4));
        assertEquals(52, TabLayout.tabWidthFor(262, 5));
    }

    @Test
    void allTabsAlwaysFitInsideTheWindow() {
        for (int tabs = 1; tabs <= 12; tabs++)
            assertTrue(TabLayout.tabWidthFor(262, tabs) * tabs <= 262, "tabs " + tabs);
    }

    @Test
    void noTabsDoesNotDivideByZero() {
        assertEquals(CodexConstants.TAB_WIDTH, TabLayout.tabWidthFor(262, 0));
    }
}
