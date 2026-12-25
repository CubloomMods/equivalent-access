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

class PayIncomeUseCaseTest {
    private long balance = 1_000;

    private final Wallet wallet =
            new Wallet() {
                @Override
                public boolean tryCharge(long emc) {
                    if (balance < emc) return false;
                    balance -= emc;
                    return true;
                }

                @Override
                public boolean add(long emc) {
                    balance += emc;
                    return true;
                }
            };

    private static final class FakeEstate implements Estate {
        private final Map<String, Integer> owned = new HashMap<>();
        private long earned;
        private long carry;

        @Override
        public int owned(String generatorId) {
            return owned.getOrDefault(generatorId, 0);
        }

        @Override
        public int totalOwned() {
            return owned.values().stream().mapToInt(Integer::intValue).sum();
        }

        @Override
        public void add(String generatorId) {
            owned.merge(generatorId, 1, Integer::sum);
        }

        @Override
        public long earned() {
            return earned;
        }

        @Override
        public void addEarned(long emc) {
            earned += emc;
        }

        @Override
        public long carry() {
            return carry;
        }

        @Override
        public void setCarry(long emcTicks) {
            carry = emcTicks;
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

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executePaysBaseAndGeneratorIncomeAndKeepsTheFraction() {
            estate.add("g");

            tick(20);

            assertEquals(1_001, balance);
            assertEquals(1, estate.earned());
            assertEquals(600, estate.carry());
        }

        @Test
        void executePaysTheCarriedFractionWithTheNextPayout() {
            tick(20);
            tick(40);

            assertEquals(1_001, balance);
            assertEquals(0, estate.carry());
        }

        @Test
        void executeCountsNothingAsEarnedWhenTheAccountRefuses() {
            estate.add("g");
            Wallet closed =
                    new Wallet() {
                        @Override
                        public boolean tryCharge(long emc) {
                            return false;
                        }

                        @Override
                        public boolean add(long emc) {
                            return false;
                        }
                    };

            pay.execute(new PayIncomeParams(20, estate, closed));

            assertEquals(0, estate.earned());
            assertEquals(600, estate.carry());
        }

        @Test
        void executeDoesNothingBetweenIntervals() {
            tick(19);

            assertEquals(0, estate.carry());
        }
    }
}
