package com.equivalentaccess.features.economy.domain.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link EconomySettingsEntity}. */
class EconomySettingsEntityTest {
    /** Cases for the constructor. */
    @Nested
    @DisplayName("Class EconomySettingsEntity behaves correctly")
    class Settings {
        /** Nothing and the whole buy price are both allowed. */
        @Test
        void constructorWithThePercentageAtEitherEndKeepsIt() {
            assertEquals(0, new EconomySettingsEntity(0).sellPercent());
            assertEquals(100, new EconomySettingsEntity(100).sellPercent());
        }

        /** Less than nothing and more than buying are refused. */
        @Test
        void constructorOutOfRangeThrows() {
            assertThrows(IllegalArgumentException.class, () -> new EconomySettingsEntity(-1));
            assertThrows(IllegalArgumentException.class, () -> new EconomySettingsEntity(101));
        }
    }

    /** Cases for {@code forSigilPrices()}. */
    @Nested
    @DisplayName("Method forSigilPrices() behaves correctly")
    class ForSigilPrices {
        /** A world that pays more than the mod does prices sigils by what it pays. */
        @Test
        void forSigilPricesAboveTheDefaultKeepsThePercentage() {
            assertEquals(100, new EconomySettingsEntity(100).forSigilPrices().sellPercent());
        }

        /** A world that pays less does not get cheaper sigils. */
        @Test
        void forSigilPricesBelowTheDefaultUsesTheDefault() {
            assertEquals(75, new EconomySettingsEntity(0).forSigilPrices().sellPercent());
            assertEquals(75, new EconomySettingsEntity(74).forSigilPrices().sellPercent());
        }

        /** The pack's coins stay the ones amounts are written in. */
        @Test
        void forSigilPricesKeepsTheMoney() {
            MoneyEntity money =
                    new MoneyEntity(
                            List.of(new CoinEntity("coin", Optional.empty(), "c", false, 1)));

            assertEquals(money, new EconomySettingsEntity(0, money).forSigilPrices().money());
        }

        /** At the default itself nothing changes. */
        @Test
        void forSigilPricesAtTheDefaultChangesNothing() {
            EconomySettingsEntity settings = new EconomySettingsEntity(75);

            assertEquals(settings, settings.forSigilPrices());
        }
    }
}
