package com.equivalentaccess.core.constants;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums.PriceTooltips;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PriceTooltips}. */
class PriceTooltipsTest {
    /** Cases for {@code shows()}. */
    @Nested
    @DisplayName("Method shows() behaves correctly")
    class Shows {
        /** Inside the Codex every choice shows the lines. */
        @Test
        void showsInsideTheCodexAlwaysShows() {
            for (PriceTooltips choice : PriceTooltips.values()) {
                assertTrue(choice.shows(true, false));
            }
        }

        /** Outside it the choice decides. */
        @Test
        void showsOutsideTheCodexFollowsTheChoice() {
            assertTrue(PriceTooltips.ALWAYS.shows(false, false));
            assertFalse(PriceTooltips.SHIFT.shows(false, false));
            assertTrue(PriceTooltips.SHIFT.shows(false, true));
            assertFalse(PriceTooltips.OFF.shows(false, true));
        }
    }
}
