package com.equivalentaccess.features.economy.data.repositories;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ScaledEconomyRepository}. */
class ScaledEconomyRepositoryTest {
    /** The sale percentage of a pack that buys at 100 and sells at {@code sell}. */
    private static int sells(int sell, int saleIncome) {
        return new ScaledEconomyRepository(
                        () -> new EconomySettingsEntity(100, sell), () -> saleIncome)
                .get()
                .sellPercent();
    }

    /** Cases for {@code get()}. */
    @Nested
    @DisplayName("Method get() behaves correctly")
    class Get {
        /** Sale income scales what a sale pays and leaves the buy price. */
        @Test
        void getWithASaleIncomeScalesOnlyTheSale() {
            assertEquals(0, sells(75, 0));
            assertEquals(75, sells(75, 100));
            assertEquals(37, sells(75, 50));
            assertEquals(
                    100,
                    new ScaledEconomyRepository(() -> new EconomySettingsEntity(100, 75), () -> 0)
                            .get()
                            .buyPercent());
        }

        /** A sale never pays more than buying costs, even where the pack said so. */
        @Test
        void getWithASaleAboveTheBuyPriceHoldsItThere() {
            assertEquals(100, sells(75, 200));
            assertEquals(100, sells(150, 100));
        }
    }
}
