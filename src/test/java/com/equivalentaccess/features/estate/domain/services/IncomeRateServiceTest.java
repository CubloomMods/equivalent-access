package com.equivalentaccess.features.estate.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.HoldingTierEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link IncomeRateService}. */
class IncomeRateServiceTest {

    /** The income of one holding under test settings. */
    private final IncomeRateService rate =
            new IncomeRateService(
                    () ->
                            List.of(
                                    new HoldingEntity(
                                            "g",
                                            "G",
                                            "i",
                                            1,
                                            60,
                                            1,
                                            List.of(
                                                    new HoldingTierEntity(
                                                            2,
                                                            100,
                                                            Optional.empty(),
                                                            Optional.empty())),
                                            Optional.empty(),
                                            Optional.empty(),
                                            Optional.empty())),
                    () -> new IncomeSettingsEntity(30, 0));

    /** An estate with nothing but what is added to it. */
    private static EstateRepository estateOwningNothing() {
        return new EstateRepository() {
            /** None owned. */
            @Override
            public int owned(String holdingId) {
                return 0;
            }

            /** None owned. */
            @Override
            public int totalOwned() {
                return 0;
            }

            /** Not needed here. */
            @Override
            public void add(String holdingId, int count) {}

            /** Nothing earned. */
            @Override
            public long earned() {
                return 0;
            }

            /** Not needed here. */
            @Override
            public void addEarned(long amount) {}

            /** No fraction. */
            @Override
            public long carry() {
                return 0;
            }

            /** Not needed here. */
            @Override
            public void setCarry(long amountTicks) {}

            /** Nothing stored. */
            @Override
            public Optional<StoredIncomeEntity> stored(String holdingId) {
                return Optional.empty();
            }

            /** Not needed here. */
            @Override
            public void store(String holdingId, StoredIncomeEntity stored) {}
        };
    }

    /** Cases for {@code perMinute()}. */
    @Nested
    @DisplayName("Method perMinute() behaves correctly")
    class PerMinuteCalls {
        /** The base income is paid on top of the holdings, bonuses included. */
        @Test
        void perMinuteAddsEveryOwnedHoldingToTheBase() {
            EstateRepository estate =
                    new EstateRepository() {
                        /** The fixed count. */
                        @Override
                        public int owned(String holdingId) {
                            return 2;
                        }

                        /** The fixed total. */
                        @Override
                        public int totalOwned() {
                            return 2;
                        }

                        /** Adds to what is kept. */
                        @Override
                        public void add(String holdingId, int count) {}

                        /** Nothing earned. */
                        @Override
                        public long earned() {
                            return 0;
                        }

                        /** Not needed here. */
                        @Override
                        public void addEarned(long amount) {}

                        /** No fraction. */
                        @Override
                        public long carry() {
                            return 0;
                        }

                        /** Not needed here. */
                        @Override
                        public void setCarry(long amountTicks) {}

                        /** Nothing stored. */
                        @Override
                        public Optional<StoredIncomeEntity> stored(String holdingId) {
                            return Optional.empty();
                        }

                        /** Not needed here. */
                        @Override
                        public void store(String holdingId, StoredIncomeEntity stored) {}
                    };

            assertEquals(270, rate.perMinute(estate));
        }

        /** A pack with a huge base income must not wrap around. */
        @Test
        void perMinuteStaysBelowOverflow() {
            IncomeRateService huge =
                    new IncomeRateService(
                            List::of, () -> new IncomeSettingsEntity(Long.MAX_VALUE, 0));

            assertEquals(Constants.Income.MOST_AMOUNT, huge.perMinute(estateOwningNothing()));
        }
    }
}
