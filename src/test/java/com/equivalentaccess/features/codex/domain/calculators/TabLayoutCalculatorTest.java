package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.codex.domain.entities.TabSlotEntity;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link TabLayoutCalculator}. */
class TabLayoutCalculatorTest {

    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** The open tab gets what it asks and the others share the rest up to the edge. */
        @Test
        void ofGivesTheOpenTabItsWidthAndFillsTheRow() {
            List<TabSlotEntity> slots = TabLayoutCalculator.of(180, 5, 2, 53);

            assertEquals(new TabSlotEntity(62, 56), slots.get(2));
            assertEquals(new TabSlotEntity(0, 30), slots.get(0));
            assertEquals(180, slots.get(4).x() + slots.get(4).width());
        }

        /** Few tabs do not stretch across the whole row. */
        @Test
        void ofKeepsClosedTabsNarrowWhenThereAreFew() {
            List<TabSlotEntity> slots = TabLayoutCalculator.of(180, 2, 0, 60);

            assertEquals(60, slots.get(0).width());
            assertEquals(Constants.Codex.CLOSED_TAB_WIDEST, slots.get(1).width());
        }

        /** A long name gives way before the closed tabs get too narrow for their icons. */
        @Test
        void ofNarrowsTheOpenTabForTheClosedOnes() {
            List<TabSlotEntity> slots = TabLayoutCalculator.of(180, 7, 0, 120);

            assertEquals(Constants.Codex.CLOSED_TAB_NARROWEST, slots.get(1).width());
            assertEquals(66, slots.get(0).width());
        }

        /** However many tabs there are, they stay inside the row. */
        @Test
        void ofNeverOverflowsTheRow() {
            for (int tabs = 1; tabs <= 30; tabs++) {
                List<TabSlotEntity> slots = TabLayoutCalculator.of(180, tabs, tabs - 1, 70);
                TabSlotEntity last = slots.get(tabs - 1);

                assertEquals(tabs, slots.size());
                assertTrue(last.x() + last.width() <= 180, "tabs " + tabs);
                assertTrue(last.width() > 0, "tabs " + tabs);
            }
        }

        /** No tabs have no places. */
        @Test
        void ofNoTabsIsEmpty() {
            assertEquals(List.of(), TabLayoutCalculator.of(180, 0, 0, 50));
        }
    }
}
