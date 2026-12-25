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

class GrantGeneratorUseCaseTest {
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

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeAddsAKnownGeneratorForFree() {
            new GrantGeneratorUseCase(generators).execute(new GrantGeneratorParams("g", estate));

            assertEquals(1, estate.owned("g"));
        }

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
