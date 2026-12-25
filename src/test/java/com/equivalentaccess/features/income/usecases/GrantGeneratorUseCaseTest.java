package com.equivalentaccess.features.income.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link GrantGeneratorUseCase}. */
class GrantGeneratorUseCaseTest {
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

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Deeds are quest rewards. */
        @Test
        void executeAddsAKnownGeneratorForFree() {
            new GrantGeneratorUseCase(generators).execute(new GrantGeneratorParams("g", estate));

            assertEquals(1, estate.owned("g"));
        }

        /** The deed must be kept. */
        @Test
        void executeAddsNothingForAnUnknownGenerator() {
            assertEquals(
                    Optional.empty(),
                    new GrantGeneratorUseCase(generators)
                            .execute(new GrantGeneratorParams("x", estate)));
            assertEquals(0, estate.totalOwned());
        }
    }
}
