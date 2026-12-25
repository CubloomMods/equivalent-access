package com.equivalentaccess.features.value.domain;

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
        void constructorWithSellAboveBuyKeepsBoth() {
            assertEquals(51, new EconomySettings(50, 51).sellPercent());
        }

        @Test
        void constructorWithNothingToPayThrows() {
            assertThrows(IllegalArgumentException.class, () -> new EconomySettings(0, 0));
            assertThrows(IllegalArgumentException.class, () -> new EconomySettings(100, -1));
        }
    }

    @Nested
    @DisplayName("Method sellsAboveBuying() behaves correctly")
    class SellsAboveBuying {
        @Test
        void sellsAboveBuyingIsTrueOnlyAboveTheBuyPercentage() {
            org.junit.jupiter.api.Assertions.assertTrue(
                    new EconomySettings(50, 51).sellsAboveBuying());
            org.junit.jupiter.api.Assertions.assertFalse(
                    new EconomySettings(50, 50).sellsAboveBuying());
        }
    }
}
