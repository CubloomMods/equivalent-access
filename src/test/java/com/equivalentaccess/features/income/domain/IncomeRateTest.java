package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.IncomeConstants;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link IncomeRate}. */
class IncomeRateTest {

    /** The income of one holding under test settings. */
    private final IncomeRate rate =
            new IncomeRate(
                    () ->
                            List.of(
                                    new Holding(
                                            "g",
                                            "G",
                                            "i",
                                            1,
                                            60,
                                            1,
                                            List.of(
                                                    new HoldingTier(
                                                            2,
                                                            100,
                                                            Optional.empty(),
                                                            Optional.empty())),
                                            Optional.empty(),
                                            Optional.empty())),
                    () -> new IncomeSettings(30, 0));

    /** An estate with nothing but what is added to it. */
    private static Estate estateOwningNothing() {
        return new Estate() {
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
            public void add(String holdingId) {}

            /** Nothing earned. */
            @Override
            public long earned() {
                return 0;
            }

            /** Not needed here. */
            @Override
            public void addEarned(long copper) {}

            /** No fraction. */
            @Override
            public long carry() {
                return 0;
            }

            /** Not needed here. */
            @Override
            public void setCarry(long copperTicks) {}

            /** Nothing stored. */
            @Override
            public Optional<StoredIncome> stored(String holdingId) {
                return Optional.empty();
            }

            /** Not needed here. */
            @Override
            public void store(String holdingId, StoredIncome stored) {}
        };
    }

    /** Cases for {@code perMinute()}. */
    @Nested
    @DisplayName("Method perMinute() behaves correctly")
    class PerMinuteCalls {
        /** The base income is paid on top of the holdings, bonuses included. */
        @Test
        void perMinuteAddsEveryOwnedHoldingToTheBase() {
            Estate estate =
                    new Estate() {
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
                        public void add(String holdingId) {}

                        /** Nothing earned. */
                        @Override
                        public long earned() {
                            return 0;
                        }

                        /** Not needed here. */
                        @Override
                        public void addEarned(long copper) {}

                        /** No fraction. */
                        @Override
                        public long carry() {
                            return 0;
                        }

                        /** Not needed here. */
                        @Override
                        public void setCarry(long copperTicks) {}

                        /** Nothing stored. */
                        @Override
                        public Optional<StoredIncome> stored(String holdingId) {
                            return Optional.empty();
                        }

                        /** Not needed here. */
                        @Override
                        public void store(String holdingId, StoredIncome stored) {}
                    };

            assertEquals(270, rate.perMinute(estate));
        }

        /** A pack with a huge base income must not wrap around. */
        @Test
        void perMinuteStaysBelowOverflow() {
            IncomeRate huge = new IncomeRate(List::of, () -> new IncomeSettings(Long.MAX_VALUE, 0));

            assertEquals(IncomeConstants.MOST_COPPER, huge.perMinute(estateOwningNothing()));
        }
    }
}
