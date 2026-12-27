package com.equivalentaccess.features.estate.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link StoredIncomeEntity}. */
class StoredIncomeEntityTest {
    /** Cases for {@code grownTo()}. */
    @Nested
    @DisplayName("Method grownTo() behaves correctly")
    class GrownToCalls {
        /** Half a minute at 90 a minute is 45. */
        @Test
        void grownToAddsTheTimeSinceTheLastCount() {
            StoredIncomeEntity grown = new StoredIncomeEntity(0, 100, 10).grownTo(700, 90, 10);

            assertEquals(45, grown.copper());
            assertEquals(700, grown.settledAt());
        }

        /** The cap is that many minutes of income. */
        @Test
        void grownToStopsAtTheCap() {
            assertEquals(180, new StoredIncomeEntity(0, 0, 2).grownTo(1_000_000, 90, 2).copper());
        }

        /** A pack that lowers the cap takes nothing away. */
        @Test
        void grownToKeepsMoreThanTheCap() {
            assertEquals(500, new StoredIncomeEntity(600_000, 0, 2).grownTo(1_200, 90, 2).copper());
        }

        /** Without a cap the income is paid elsewhere, and what was stored stays. */
        @Test
        void grownToStoresNothingMoreWithoutACap() {
            assertEquals(
                    new StoredIncomeEntity(7, 1_200, 0),
                    new StoredIncomeEntity(7, 0, 0).grownTo(1_200, 90, 0));
        }

        /** The time before a cap was removed is still stored, up to that cap. */
        @Test
        void grownToFillsTheRemovedCapOnce() {
            StoredIncomeEntity grown = new StoredIncomeEntity(0, 0, 2).grownTo(1_000_000, 90, 0);

            assertEquals(180, grown.copper());
            assertEquals(0, grown.capMinutes());
            assertEquals(180, grown.grownTo(2_000_000, 90, 0).copper());
        }

        /** A game time that went back adds nothing. */
        @Test
        void grownToAddsNothingForAnEarlierTime() {
            assertEquals(
                    new StoredIncomeEntity(7, 500, 5),
                    new StoredIncomeEntity(7, 500, 5).grownTo(10, 90, 5));
        }

        /** Huge pack numbers must not wrap around. */
        @Test
        void grownToStaysBelowOverflow() {
            StoredIncomeEntity grown =
                    new StoredIncomeEntity(1, 0, 1)
                            .grownTo(Long.MAX_VALUE, Long.MAX_VALUE, Integer.MAX_VALUE);

            assertEquals(Long.MAX_VALUE, grown.copperTicks());
        }
    }

    /** Cases for {@code collected()}. */
    @Nested
    @DisplayName("Method collected() behaves correctly")
    class CollectedCalls {
        /** A fraction of a copper is never lost. */
        @Test
        void collectedKeepsTheFraction() {
            assertEquals(
                    new StoredIncomeEntity(1, 9, 5),
                    new StoredIncomeEntity(2_401, 9, 5).collected());
        }
    }
}
