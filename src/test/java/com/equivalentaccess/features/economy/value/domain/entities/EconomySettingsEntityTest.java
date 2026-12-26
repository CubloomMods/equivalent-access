package com.equivalentaccess.features.economy.value.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link EconomySettingsEntity}. */
class EconomySettingsEntityTest {
    /** Cases for {@code EconomySettings} as a whole. */
    @Nested
    @DisplayName("Class EconomySettings behaves correctly")
    class Settings {
        /** Selling at the buy price is allowed. */
        @Test
        void constructorWithSellEqualToBuyKeepsBoth() {
            assertEquals(50, new EconomySettingsEntity(50, 50).sellPercent());
        }

        /** A pack may pay more than it charges. */
        @Test
        void constructorWithSellAboveBuyKeepsBoth() {
            assertEquals(51, new EconomySettingsEntity(50, 51).sellPercent());
        }

        /** A zero price to buy or a negative one to sell is refused. */
        @Test
        void constructorWithNothingToPayThrows() {
            assertThrows(IllegalArgumentException.class, () -> new EconomySettingsEntity(0, 0));
            assertThrows(IllegalArgumentException.class, () -> new EconomySettingsEntity(100, -1));
        }
    }

    /** Cases for {@code sellsAboveBuying()}. */
    @Nested
    @DisplayName("Method sellsAboveBuying() behaves correctly")
    class SellsAboveBuying {
        /** Only a sale above the purchase price counts as above. */
        @Test
        void sellsAboveBuyingIsTrueOnlyAboveTheBuyPercentage() {
            org.junit.jupiter.api.Assertions.assertTrue(
                    new EconomySettingsEntity(50, 51).sellsAboveBuying());
            org.junit.jupiter.api.Assertions.assertFalse(
                    new EconomySettingsEntity(50, 50).sellsAboveBuying());
        }
    }
}
