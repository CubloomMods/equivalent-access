package com.equivalentaccess.features.income.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link IncomeRate}. */
class IncomeRateTest {

    /** The income of one generator under test settings. */
    private final IncomeRate rate =
            new IncomeRate(
                    () -> List.of(new Generator("g", "G", "i", 1, 60, 1)),
                    () -> new IncomeSettings(30, 20));

    /** Cases for {@code perMinute()}. */
    @Nested
    @DisplayName("Method perMinute() behaves correctly")
    class PerMinuteCalls {
        /** The base income is paid on top of the generators. */
        @Test
        void perMinuteAddsEveryOwnedGeneratorToTheBase() {
            Estate estate =
                    new Estate() {
                        /** The fixed count. */
                        @Override
                        public int owned(String generatorId) {
                            return 2;
                        }

                        /** The fixed total. */
                        @Override
                        public int totalOwned() {
                            return 2;
                        }

                        /** Adds to what is kept. */
                        @Override
                        public void add(String generatorId) {}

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
                    };

            assertEquals(150, rate.perMinute(estate));
        }
    }
}
