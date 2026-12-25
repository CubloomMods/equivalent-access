package com.equivalentaccess.features.income.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.shared.economy.Wallet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class BuyGeneratorUseCaseTest {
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

    private Optional<Enums.FailureReason> buy(String id) {
        return new BuyGeneratorUseCase(generators)
                .execute(new BuyGeneratorParams(id, estate, wallet))
                .map(Failure::reason);
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeChargesTheGrownPriceAndAddsTheGenerator() {
            estate.add("g");

            assertEquals(Optional.empty(), buy("g"));
            assertEquals(800, balance);
            assertEquals(2, estate.owned("g"));
        }

        @Test
        void executeChangesNothingWhenThePlayerCannotAffordIt() {
            balance = 99;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy("g"));
            assertEquals(0, estate.owned("g"));
        }

        @Test
        void executeReportsAnUnknownGenerator() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), buy("x"));
            assertEquals(1_000, balance);
        }
    }
}
