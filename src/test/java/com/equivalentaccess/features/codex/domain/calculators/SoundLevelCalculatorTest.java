package com.equivalentaccess.features.codex.domain.calculators;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SoundLevelCalculator}. */
class SoundLevelCalculatorTest {
    /** Cases for {@code of()}. */
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        /** Sixty percent is a volume of 0.6. */
        @Test
        void ofTurnsThePercentageIntoAShare() {
            assertEquals(0.6f, SoundLevelCalculator.of(true, 60));
        }

        /** A percentage out of range is held within silent and full. */
        @Test
        void ofStaysInsideItsRange() {
            assertEquals(1f, SoundLevelCalculator.of(true, 250));
            assertEquals(0f, SoundLevelCalculator.of(true, -5));
        }

        /** Sounds turned off are silent at any volume. */
        @Test
        void ofWithSoundsOffIsSilent() {
            assertEquals(0f, SoundLevelCalculator.of(false, 100));
        }
    }
}
