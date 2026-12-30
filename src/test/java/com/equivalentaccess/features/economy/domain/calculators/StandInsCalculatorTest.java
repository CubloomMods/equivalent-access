package com.equivalentaccess.features.economy.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.Changes;
import com.equivalentaccess.features.economy.domain.entities.PackPricesEntity;
import com.equivalentaccess.features.economy.domain.entities.StandInsEntity;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link StandInsCalculator}. */
class StandInsCalculatorTest {
    /** Cases for {@code calculate()}. */
    @Nested
    @DisplayName("Method calculate() behaves correctly")
    class Calculate {
        /** A chain is followed to its end, and the pack's lesson beats the mod's. */
        @Test
        void calculateFollowsAChainOfStandIns() {
            StandInsEntity found =
                    StandInsCalculator.calculate(
                            Map.of("a:book", "a:paper"),
                            Changes.of(Map.of(), Map.of(), Map.of("a:tome", Optional.of("a:book"))),
                            new PackPricesEntity(Map.of(), Map.of()));

            assertEquals(Map.of("a:tome", "a:paper", "a:book", "a:paper"), found.copies());
            assertEquals(Optional.of("a:paper"), found.taught().get("a:tome"));
        }

        /** A circle leads nowhere, and "never" reaches what stands for it. */
        @Test
        void calculateIgnoresCirclesAndPassesOnNever() {
            StandInsEntity found =
                    StandInsCalculator.calculate(
                            Map.of("a:x", "a:y", "a:y", "a:x", "a:b", "a:c"),
                            Changes.of(Map.of(), Map.of(), Map.of("a:c", Optional.empty())),
                            new PackPricesEntity(Map.of(), Map.of()));

            assertEquals(Map.of("a:b", "a:c"), found.copies());
            assertEquals(Optional.empty(), found.taught().get("a:b"));
        }
    }
}
