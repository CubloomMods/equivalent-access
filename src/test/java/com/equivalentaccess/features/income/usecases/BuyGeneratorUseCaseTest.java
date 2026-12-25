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

/** Tests of {@link BuyGeneratorUseCase}. */
class BuyGeneratorUseCaseTest {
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

    private Optional<Enums.FailureReason> buy(String id) {
        return new BuyGeneratorUseCase(generators)
                .execute(new BuyGeneratorParams(id, estate, wallet))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Each owned generator raises the next price. */
        @Test
        void executeChargesTheGrownPriceAndAddsTheGenerator() {
            estate.add("g");

            assertEquals(Optional.empty(), buy("g"));
            assertEquals(800, balance);
            assertEquals(2, estate.owned("g"));
        }

        /** No generator without payment. */
        @Test
        void executeChangesNothingWhenThePlayerCannotAffordIt() {
            balance = 99;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy("g"));
            assertEquals(0, estate.owned("g"));
        }

        /** A client can ask for a generator the pack removed. */
        @Test
        void executeReportsAnUnknownGenerator() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), buy("x"));
            assertEquals(1_000, balance);
        }
    }
}
