package com.equivalentaccess.features.estate.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link HoldingStoresService}. */
class HoldingStoresServiceTest {
    /** A default cap of two hours. */
    private final HoldingStoresService stores =
            new HoldingStoresService(() -> new IncomeSettingsEntity(0, 120));

    /** Cases for {@code capacity()}. */
    @Nested
    @DisplayName("Method capacity() behaves correctly")
    class CapacityCalls {
        /** A normal holding stores two hours of its income. */
        @Test
        void capacityReturnsTheCappedMinutesOfIncome() {
            assertEquals(7_200, stores.capacity(new HoldingEntity("g", "G", "i", 1, 60, 1), 1));
        }

        /** A capacity no store can reach would never read as full. */
        @Test
        void capacityStopsAtWhatAStoreCanCount() {
            HoldingEntity huge = new HoldingEntity("g", "G", "i", 1, 100_000_000_000_000L, 1);
            long capacity = stores.capacity(huge, 1);

            assertEquals(Long.MAX_VALUE / Constants.Income.TICKS_PER_MINUTE, capacity);
            assertEquals(
                    capacity,
                    new StoredIncomeEntity(0, 0, 120)
                            .grownTo(Long.MAX_VALUE, huge.incomeOf(1), 120)
                            .copper());
        }

        /** None owned, or no cap, stores nothing. */
        @Test
        void capacityReturnsZeroWhenNothingIsStored() {
            HoldingEntity uncapped =
                    new HoldingEntity(
                            "g",
                            "G",
                            "i",
                            1,
                            60,
                            1,
                            List.of(),
                            Optional.of(0),
                            Optional.empty(),
                            Optional.empty());

            assertEquals(0, stores.capacity(uncapped, 1));
            assertEquals(0, stores.capacity(new HoldingEntity("g", "G", "i", 1, 60, 1), 0));
        }
    }

    /** Cases for {@code capMinutes()}. */
    @Nested
    @DisplayName("Method capMinutes() behaves correctly")
    class CapMinutesCalls {
        /** A holding's own cap wins, also when it removes it. */
        @Test
        void capMinutesPrefersTheHoldingsOwn() {
            assertEquals(120, stores.capMinutes(new HoldingEntity("g", "G", "i", 1, 1, 1), 0));
            assertEquals(
                    0,
                    stores.capMinutes(
                            new HoldingEntity(
                                    "g",
                                    "G",
                                    "i",
                                    1,
                                    1,
                                    1,
                                    List.of(),
                                    Optional.of(0),
                                    Optional.empty(),
                                    Optional.empty()),
                            0));
        }
    }
}
