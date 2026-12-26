package com.equivalentaccess.features.codex.domain.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SaleFloatState}. */
class SaleFloatStateTest {
    /** The amount that floats after selling. */
    private final SaleFloatState shown = new SaleFloatState();

    /** Lets this many ticks pass. */
    private void ticks(int count) {
        for (int i = 0; i < count; i++) shown.tick();
    }

    /** Cases for {@code add()}. */
    @Nested
    @DisplayName("Method add() behaves correctly")
    class Add {
        /** Quick sales add up in one amount. */
        @Test
        void addOfSalesCloseTogetherShowsTheirSum() {
            shown.add(5);
            shown.add(7);

            assertEquals(12, shown.amount());
            assertEquals(2, shown.sales());
        }

        /** A sale after the amount faded shows alone. */
        @Test
        void addAfterTheLastFadedStartsAgain() {
            shown.add(5);
            ticks(40);
            shown.add(7);

            assertEquals(7, shown.amount());
        }

        /** A sale worth nothing still counts for its sound. */
        @Test
        void addOfNothingIsCountedButNotShown() {
            shown.add(0);

            assertFalse(shown.showing());
            assertEquals(1, shown.sales());
        }
    }

    /** Cases for {@code tick()}. */
    @Nested
    @DisplayName("Method tick() behaves correctly")
    class Tick {
        /** The amount lasts forty ticks. */
        @Test
        void tickEndsTheAmountAfterTwoSeconds() {
            shown.add(5);
            ticks(39);
            assertTrue(shown.showing());
            ticks(1);
            assertFalse(shown.showing());
        }
    }

    /** Cases for {@code clear()}. */
    @Nested
    @DisplayName("Method clear() behaves correctly")
    class Clear {
        /** Clearing removes the amount at once. */
        @Test
        void clearHidesTheAmount() {
            shown.add(5);
            shown.clear();

            assertFalse(shown.showing());
        }
    }
}
