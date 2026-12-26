package com.equivalentaccess.features.estate.domain.states;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link FullWatchState}. */
class FullWatchStateTest {
    /** A player who has heard nothing yet. */
    private final FullWatchState watch = new FullWatchState();

    /** Cases for {@code newlyFull()}. */
    @Nested
    @DisplayName("Method newlyFull() behaves correctly")
    class NewlyFullCalls {
        /** Several filling together come in one answer. */
        @Test
        void newlyFullReturnsEveryHoldingThatJustFilled() {
            assertEquals(List.of("a", "b"), watch.newlyFull(List.of("a", "b")));
        }

        /** A holding that stays full is not told again. */
        @Test
        void newlyFullTellsAFillingOnce() {
            watch.newlyFull(List.of("a"));

            assertEquals(List.of("b"), watch.newlyFull(List.of("a", "b")));
            assertEquals(List.of(), watch.newlyFull(List.of("a", "b")));
        }

        /** After collecting, the next filling is news again. */
        @Test
        void newlyFullTellsAgainAfterTheHoldingWasEmptied() {
            watch.newlyFull(List.of("a"));
            watch.newlyFull(List.of());

            assertEquals(List.of("a"), watch.newlyFull(List.of("a")));
        }
    }
}
