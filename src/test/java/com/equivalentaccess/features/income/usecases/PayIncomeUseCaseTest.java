package com.equivalentaccess.features.income.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;
import com.equivalentaccess.shared.economy.Wallet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PayIncomeUseCase}. */
class PayIncomeUseCaseTest {
    private long balance = 1_000;

    private final Wallet wallet =
            new Wallet() {
                /** Takes from the balance when it is enough. */
                @Override
                public boolean tryCharge(long copper) {
                    if (balance < copper) return false;
                    balance -= copper;
                    return true;
                }

                /** Adds to what is kept. */
                @Override
                public boolean add(long copper) {
                    balance += copper;
                    return true;
                }
            };

    private static final class FakeEstate implements Estate {
        private final Map<String, Integer> owned = new HashMap<>();
        private long earned;
        private long carry;

        /** Test double: the count kept in memory. */
        @Override
        public int owned(String generatorId) {
            return owned.getOrDefault(generatorId, 0);
        }

        /** Test double: the sum of the counts. */
        @Override
        public int totalOwned() {
            return owned.values().stream().mapToInt(Integer::intValue).sum();
        }

        /** Test double: counts one more. */
        @Override
        public void add(String generatorId) {
            owned.merge(generatorId, 1, Integer::sum);
        }

        /** Test double: the total kept in memory. */
        @Override
        public long earned() {
            return earned;
        }

        /** Test double: adds to the total. */
        @Override
        public void addEarned(long copper) {
            earned += copper;
        }

        /** Test double: the fraction kept in memory. */
        @Override
        public long carry() {
            return carry;
        }

        /** Test double: keeps the fraction. */
        @Override
        public void setCarry(long copperTicks) {
            carry = copperTicks;
        }
    }

    private final FakeEstate estate = new FakeEstate();
    private final GeneratorRepository generators =
            () -> List.of(new Generator("g", "G", "i", 100, 60, 2));

    private final IncomeSettingsRepository settings = () -> new IncomeSettings(30, 20);
    private final PayIncomeUseCase pay =
            new PayIncomeUseCase(settings, new IncomeRate(generators, settings));

    private void tick(int serverTick) {
        pay.execute(new PayIncomeParams(serverTick, estate, wallet));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** 90 per minute is 1.5 per second. */
        @Test
        void executePaysBaseAndGeneratorIncomeAndKeepsTheFraction() {
            estate.add("g");

            tick(20);

            assertEquals(1_001, balance);
            assertEquals(1, estate.earned());
            assertEquals(600, estate.carry());
        }

        /** Rounding must lose nothing over time. */
        @Test
        void executePaysTheCarriedFractionWithTheNextPayout() {
            tick(20);
            tick(40);

            assertEquals(1_001, balance);
            assertEquals(0, estate.carry());
        }

        /** Lifetime earnings only count copper that arrived. */
        @Test
        void executeCountsNothingAsEarnedWhenTheAccountRefuses() {
            estate.add("g");
            Wallet closed =
                    new Wallet() {
                        /** Takes from the balance when it is enough. */
                        @Override
                        public boolean tryCharge(long copper) {
                            return false;
                        }

                        /** Adds to what is kept. */
                        @Override
                        public boolean add(long copper) {
                            return false;
                        }
                    };

            pay.execute(new PayIncomeParams(20, estate, closed));

            assertEquals(0, estate.earned());
            assertEquals(600, estate.carry());
        }

        /** Payouts follow the configured interval. */
        @Test
        void executeDoesNothingBetweenIntervals() {
            tick(19);

            assertEquals(0, estate.carry());
        }
    }
}
