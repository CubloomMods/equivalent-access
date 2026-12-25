package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SaleFloatTest {
    private final SaleFloat shown = new SaleFloat();

    private void ticks(int count) {
        for (int i = 0; i < count; i++) shown.tick();
    }

    @Nested
    @DisplayName("Method add() behaves correctly")
    class Add {
        @Test
        void addOfSalesCloseTogetherShowsTheirSum() {
            shown.add(5);
            shown.add(7);

            assertEquals(12, shown.amount());
            assertEquals(2, shown.sales());
        }

        @Test
        void addAfterTheLastFadedStartsAgain() {
            shown.add(5);
            ticks(40);
            shown.add(7);

            assertEquals(7, shown.amount());
        }

        @Test
        void addOfNothingIsCountedButNotShown() {
            shown.add(0);

            assertFalse(shown.showing());
            assertEquals(1, shown.sales());
        }
    }

    @Nested
    @DisplayName("Method tick() behaves correctly")
    class Tick {
        @Test
        void tickEndsTheAmountAfterTwoSeconds() {
            shown.add(5);
            ticks(39);
            assertTrue(shown.showing());
            ticks(1);
            assertFalse(shown.showing());
        }
    }

    @Nested
    @DisplayName("Method clear() behaves correctly")
    class Clear {
        @Test
        void clearHidesTheAmount() {
            shown.add(5);
            shown.clear();

            assertFalse(shown.showing());
        }
    }
}
