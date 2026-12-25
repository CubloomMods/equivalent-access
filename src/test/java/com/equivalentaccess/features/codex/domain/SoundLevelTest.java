package com.equivalentaccess.features.codex.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SoundLevelTest {
    @Nested
    @DisplayName("Method of() behaves correctly")
    class Of {
        @Test
        void ofTurnsThePercentageIntoAShare() {
            assertEquals(0.6f, SoundLevel.of(true, 60));
        }

        @Test
        void ofStaysInsideItsRange() {
            assertEquals(1f, SoundLevel.of(true, 250));
            assertEquals(0f, SoundLevel.of(true, -5));
        }

        @Test
        void ofWithSoundsOffIsSilent() {
            assertEquals(0f, SoundLevel.of(false, 100));
        }
    }
}
