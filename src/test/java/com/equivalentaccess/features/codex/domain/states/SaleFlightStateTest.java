package com.equivalentaccess.features.codex.domain.states;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SaleFlightState}. */
class SaleFlightStateTest {
    /** A flight takes ten ticks in these tests. */
    private static final int DURATION = 10;

    /** The flight under test. */
    private final SaleFlightState flight = new SaleFlightState();

    /** Lets this many ticks pass. */
    private void ticks(int count) {
        for (int i = 0; i < count; i++) flight.tick();
    }

    /** The balance shown now, out of a balance of 1000. */
    private long shown() {
        return flight.shown(1000, DURATION, 0);
    }

    /** Cases for {@code add()} and {@code launch()}. */
    @Nested
    @DisplayName("Class SaleFlightState behaves correctly")
    class Flight {
        /** The sale is missing from the balance until its coins arrive. */
        @Test
        void launchCountsTheBalanceUpToTheSale() {
            flight.add(100);
            assertEquals(900, shown());

            flight.launch(DURATION);
            assertEquals(900, shown());
            ticks(5);
            assertEquals(950, shown());
            ticks(5);
            assertEquals(1000, shown());
            assertEquals(1, flight.progress(DURATION, 0));
        }

        /** Between two ticks the count moves on by the part of the tick that passed. */
        @Test
        void shownMovesWithinATick() {
            flight.add(100);
            flight.launch(DURATION);
            ticks(2);

            assertEquals(925, flight.shown(1000, DURATION, 0.5f));
            assertEquals(0.25f, flight.progress(DURATION, 0.5f));
        }

        /** A sale during a flight flies with what had not arrived. */
        @Test
        void launchAddsWhatIsStillInTheAirToTheNewSale() {
            flight.add(100);
            flight.launch(DURATION);
            ticks(5);
            flight.add(40);
            flight.launch(DURATION);

            assertEquals(90, flight.amount());
            assertEquals(910, shown());
            assertEquals(2, flight.sales());
            assertEquals(2, flight.flights());
        }

        /** A sale that paid nothing is heard and moves nothing. */
        @Test
        void addOfNothingIsHeardButNothingFlies() {
            flight.add(0);
            flight.launch(DURATION);

            assertEquals(1, flight.sales());
            assertEquals(0, flight.flights());
            assertEquals(1000, shown());
        }

        /** The shown balance never goes below nothing. */
        @Test
        void shownNeverDropsBelowZero() {
            flight.add(5000);

            assertEquals(0, shown());
        }

        /** A sale that never flew, as no window saw it, is landed by the next one. */
        @Test
        void clearLandsASaleThatNeverFlew() {
            flight.add(100);
            flight.clear();

            assertEquals(1000, shown());
            assertEquals(1, flight.sales());
            assertEquals(0, flight.flights());
        }

        /** Closing the window lands everything. */
        @Test
        void clearShowsTheWholeBalanceAtOnce() {
            flight.add(100);
            flight.launch(DURATION);
            flight.add(7);
            flight.clear();

            assertEquals(1000, shown());
            assertEquals(1, flight.progress(DURATION, 0));
        }
    }
}
