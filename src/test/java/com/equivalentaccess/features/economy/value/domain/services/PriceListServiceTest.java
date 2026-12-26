package com.equivalentaccess.features.economy.value.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.entities.EconomySettingsEntity;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PriceListService}. */
class PriceListServiceTest {
    /** A gem worth 100, bought at 110% and sold at 75%. */
    private final PriceListService prices =
            new PriceListService(
                    () -> Map.of("a:gem", CopperEntity.of(100)),
                    () -> new EconomySettingsEntity(110, 75));

    /** Cases for {@code hasValue()}. */
    @Nested
    @DisplayName("Method hasValue() behaves correctly")
    class HasValue {
        /** Only listed items have a value. */
        @Test
        void hasValueIsTrueOnlyForListedItems() {
            assertTrue(prices.hasValue("a:gem"));
            assertFalse(prices.hasValue("a:rock"));
        }
    }

    /** Cases for {@code buyPrice()}. */
    @Nested
    @DisplayName("Method buyPrice() behaves correctly")
    class BuyPrice {
        /** Buying adds the percentage; an unlisted item is free of price. */
        @Test
        void buyPriceAppliesTheBuyPercentage() {
            assertEquals(110, prices.buyPrice("a:gem"));
            assertEquals(0, prices.buyPrice("a:rock"));
        }
    }

    /** Cases for {@code sellPrice()}. */
    @Nested
    @DisplayName("Method sellPrice() behaves correctly")
    class SellPrice {
        /** Wear lowers what a sale pays. */
        @Test
        void sellPriceAppliesTheSellPercentageAndTheWear() {
            assertEquals(75, prices.sellPrice("a:gem", 0, 0));
            assertEquals(38, prices.sellPrice("a:gem", 1, 2));
            assertEquals(0, prices.sellPrice("a:rock", 0, 0));
        }

        /** Impossible wear is held between new and broken. */
        @Test
        void sellPriceOfWearOutsideItsRangeIsClamped() {
            assertEquals(75, prices.sellPrice("a:gem", 500, 100));
            assertEquals(0, prices.sellPrice("a:gem", -1, 100));
            assertEquals(0, prices.sellPrice("a:gem", 0, 100));
        }
    }
}
