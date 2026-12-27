package com.equivalentaccess.features.surveyor.domain.states;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.SearchProgressEntity;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RunningSearchState}. */
class RunningSearchStateTest {
    /** The searches under test. */
    private final RunningSearchState searches = new RunningSearchState();

    /** A player. */
    private final UUID player = new UUID(1, 1);

    /** What the search answers next. */
    private SearchProgressEntity next = SearchProgressEntity.PENDING;

    /** How often the search worked. */
    private int worked;

    /** Starts a search for "p" that is given up at tick 100. */
    private void start() {
        searches.start(
                player,
                "p",
                0,
                100,
                () -> {
                    worked++;
                    return next;
                });
    }

    /** Cases for {@code step()}. */
    @Nested
    @DisplayName("Method step() behaves correctly")
    class Step {
        /** A search goes on until it says it is over. */
        @Test
        void stepKeepsASearchUntilItEnds() {
            start();
            assertEquals(Optional.of(SearchProgressEntity.PENDING), searches.step(player, "p", 1));

            next = SearchProgressEntity.done(Optional.of(new FoundSpotEntity("x:over", 1, 2)));

            assertEquals(Optional.of(next), searches.step(player, "p", 2));
            assertEquals(Optional.empty(), searches.step(player, "p", 3));
        }

        /** Out of time, it ends with nothing and works no more. */
        @Test
        void stepGivesUpAtTheLastTick() {
            start();

            assertEquals(
                    Optional.of(SearchProgressEntity.done(Optional.empty())),
                    searches.step(player, "p", 100));
            assertEquals(0, worked);
        }

        /** Another compass does not move this search on. */
        @Test
        void stepIgnoresAnotherPlace() {
            start();

            assertEquals(Optional.empty(), searches.step(player, "other", 1));
            assertEquals(0, worked);
        }
    }

    /** Cases for {@code claim()}. */
    @Nested
    @DisplayName("Method claim() behaves correctly")
    class Claim {
        /** A search under way is not replaced. */
        @Test
        void claimIsRefusedWhileASearchWorks() {
            start();

            assertFalse(searches.claim(player, 1));
            assertEquals(Optional.of(SearchProgressEntity.PENDING), searches.step(player, "p", 2));
        }

        /** Each step keeps the search under way, up to the last tick it may stand still. */
        @Test
        void claimIsRefusedUntilTheSearchStandsStillTooLong() {
            start();
            searches.step(player, "p", 50);

            assertFalse(searches.claim(player, 50 + Constants.Compass.ABANDONED_TICKS));
            assertTrue(searches.claim(player, 51 + Constants.Compass.ABANDONED_TICKS));
        }

        /** A left behind search is dropped, so the same place does not resume it. */
        @Test
        void claimDropsAnAbandonedSearch() {
            start();

            assertTrue(searches.claim(player, Constants.Compass.ABANDONED_TICKS + 1));
            assertEquals(Optional.empty(), searches.step(player, "p", 200));
        }

        /** One past its time is dropped as well, not ended as finding nothing. */
        @Test
        void claimDropsASearchPastItsTime() {
            start();

            assertTrue(searches.claim(player, 100));
            assertEquals(Optional.empty(), searches.step(player, "p", 101));
        }

        /** Another player's search is left alone. */
        @Test
        void claimLeavesAnotherPlayersSearch() {
            start();

            assertTrue(searches.claim(new UUID(2, 2), 1));
            assertTrue(searches.busy(player, 1));
        }
    }

    /** Cases for {@code busy()} and {@code forget()}. */
    @Nested
    @DisplayName("Class RunningSearchState behaves correctly")
    class Busy {
        /** Busy only while a search is being worked on, within its time. */
        @Test
        void busyEndsWithTheTimeOrThePlayer() {
            assertFalse(searches.busy(player, 0));
            start();
            assertTrue(searches.busy(player, 1));
            searches.step(player, "p", 98);
            assertTrue(searches.busy(player, 99));
            assertFalse(searches.busy(player, 100));

            searches.forget(player);
            assertFalse(searches.busy(player, 99));
        }

        /** A compass put away leaves its search behind. */
        @Test
        void busyIgnoresAnAbandonedSearch() {
            start();

            assertFalse(searches.busy(player, Constants.Compass.ABANDONED_TICKS + 1));
        }
    }
}
