package com.equivalentaccess.features.skills.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalDouble;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link RespawnHealthCalculator}. */
class RespawnHealthCalculatorTest {
    @Nested
    @DisplayName("Method health() behaves correctly")
    class Health {
        @Test
        void healthFillsAFullBodyUpToTheNewMaximumAfterADeath() {
            assertEquals(28, RespawnHealthCalculator.health(20, 20, 28, OptionalDouble.empty()));
        }

        @Test
        void healthLeavesABodyThatCameBackHurtAfterADeath() {
            assertEquals(10, RespawnHealthCalculator.health(10, 20, 28, OptionalDouble.empty()));
        }

        @Test
        void healthReturnsWhatWasHeldBeforeTheEnd() {
            assertEquals(26, RespawnHealthCalculator.health(20, 20, 28, OptionalDouble.of(26)));
            assertEquals(5, RespawnHealthCalculator.health(5, 20, 28, OptionalDouble.of(5)));
        }

        @Test
        void healthNeverPassesTheNewMaximum() {
            assertEquals(24, RespawnHealthCalculator.health(20, 20, 24, OptionalDouble.of(30)));
        }

        @Test
        void healthIsUnchangedWhenTheMaximumDidNotRise() {
            assertEquals(20, RespawnHealthCalculator.health(20, 20, 20, OptionalDouble.of(26)));
        }
    }
}
