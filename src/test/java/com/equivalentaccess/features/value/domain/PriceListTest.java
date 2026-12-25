package com.equivalentaccess.features.value.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.shared.money.Copper;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PriceListTest {
    private final PriceList prices =
            new PriceList(
                    () -> Map.of("a:gem", Copper.of(100)), () -> new EconomySettings(110, 75));

    @Nested
    @DisplayName("Method hasValue() behaves correctly")
    class HasValue {
        @Test
        void hasValueIsTrueOnlyForListedItems() {
            assertTrue(prices.hasValue("a:gem"));
            assertFalse(prices.hasValue("a:rock"));
        }
    }

    @Nested
    @DisplayName("Method buyPrice() behaves correctly")
    class BuyPrice {
        @Test
        void buyPriceAppliesTheBuyPercentage() {
            assertEquals(110, prices.buyPrice("a:gem"));
            assertEquals(0, prices.buyPrice("a:rock"));
        }
    }

    @Nested
    @DisplayName("Method sellPrice() behaves correctly")
    class SellPrice {
        @Test
        void sellPriceAppliesTheSellPercentageAndTheWear() {
            assertEquals(75, prices.sellPrice("a:gem", 0, 0));
            assertEquals(38, prices.sellPrice("a:gem", 1, 2));
            assertEquals(0, prices.sellPrice("a:rock", 0, 0));
        }

        @Test
        void sellPriceOfWearOutsideItsRangeIsClamped() {
            assertEquals(75, prices.sellPrice("a:gem", 500, 100));
            assertEquals(0, prices.sellPrice("a:gem", -1, 100));
            assertEquals(0, prices.sellPrice("a:gem", 0, 100));
        }
    }
}
