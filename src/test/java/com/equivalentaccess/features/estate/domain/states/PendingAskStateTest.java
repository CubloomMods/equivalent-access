package com.equivalentaccess.features.estate.domain.states;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PendingAskState}. */
class PendingAskStateTest {
    /** Waits forty ticks, asked for a farm at tick 100. */
    private final PendingAskState pending = new PendingAskState(40);

    /** Cases for {@code awaits()}. */
    @Nested
    @DisplayName("Method awaits() behaves correctly")
    class AwaitsCalls {
        /** A double click finds the first purchase still waiting. */
        @Test
        void awaitsTheHoldingAskedFor() {
            pending.ask("farm", 100);

            assertTrue(pending.awaits("farm", 102));
            assertFalse(pending.awaits("mine", 102));
        }

        /** A refused purchase does not block the holding for good. */
        @Test
        void awaitsNothingAfterTheWait() {
            pending.ask("farm", 100);

            assertTrue(pending.awaits("farm", 140));
            assertFalse(pending.awaits("farm", 141));
        }

        /** After the answer the next click buys again. */
        @Test
        void awaitsNothingOnceCleared() {
            pending.ask("farm", 100);
            pending.clear();

            assertFalse(pending.awaits("farm", 101));
        }
    }
}
