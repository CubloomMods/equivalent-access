package com.equivalentaccess.features.skills.client.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PanelScrollCalculator}. */
class PanelScrollCalculatorTest {
    @Nested
    @DisplayName("Method lastFitting() behaves correctly")
    class LastFitting {
        @Test
        void lastFittingCountsEveryRowThatFitsFromTheEnd() {
            assertEquals(3, PanelScrollCalculator.lastFitting(List.of(9, 3, 9), 21));
            assertEquals(2, PanelScrollCalculator.lastFitting(List.of(9, 3, 9), 20));
        }

        @Test
        void lastFittingStopsAtARowThatDoesNotFit() {
            assertEquals(1, PanelScrollCalculator.lastFitting(List.of(3, 20, 3), 10));
        }

        @Test
        void lastFittingCountsNothingWithoutRoomOrRows() {
            assertEquals(0, PanelScrollCalculator.lastFitting(List.of(9), 8));
            assertEquals(0, PanelScrollCalculator.lastFitting(List.of(9), -4));
            assertEquals(0, PanelScrollCalculator.lastFitting(List.of(), 50));
        }
    }
}
