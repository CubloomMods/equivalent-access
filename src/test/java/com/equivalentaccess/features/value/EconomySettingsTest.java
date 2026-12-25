package com.equivalentaccess.features.value;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EconomySettingsTest {
    @Nested
    @DisplayName("Class EconomySettings behaves correctly")
    class Settings {
        @Test
        void constructorWithSellEqualToBuyKeepsBoth() {
            assertEquals(50, new EconomySettings(50, 50).sellPercent());
        }

        @Test
        void constructorWithSellAboveBuyThrows() {
            assertThrows(IllegalArgumentException.class, () -> new EconomySettings(50, 51));
        }

        @Test
        void constructorWithNothingToPayThrows() {
            assertThrows(IllegalArgumentException.class, () -> new EconomySettings(0, 0));
            assertThrows(IllegalArgumentException.class, () -> new EconomySettings(100, -1));
        }
    }
}
