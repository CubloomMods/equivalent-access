package com.equivalentaccess.features.economy.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.FixedValuesEntity;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PriceListService}. */
class PriceListServiceTest {
    /** A gem worth 100, bought at 110% and sold at 75%. */
    private final PriceListService prices =
            new PriceListService(
                    () -> Map.of("a:gem", AmountEntity.of(100)),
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

    /** A gem, a rock that teaches nothing and a chip that teaches the gem. */
    private final PriceListService taught =
            new PriceListService(
                    new FixedValuesEntity(
                            Map.of(
                                    "a:gem", AmountEntity.of(100),
                                    "a:rock", AmountEntity.of(1),
                                    "a:chip", AmountEntity.of(2)),
                            Map.of(
                                    "a:rock", Optional.empty(),
                                    "a:chip", Optional.of("a:gem"))),
                    () -> new EconomySettingsEntity(110, 75));

    /** Cases for {@code teaches()}. */
    @Nested
    @DisplayName("Method teaches() behaves correctly")
    class Teaches {
        /** An item teaches itself unless the values say otherwise. */
        @Test
        void teachesTheItemItsStandInOrNothing() {
            assertEquals(Optional.of("a:gem"), taught.teaches("a:gem"));
            assertEquals(Optional.of("a:gem"), taught.teaches("a:chip"));
            assertEquals(Optional.empty(), taught.teaches("a:rock"));
        }
    }

    /** Cases for {@code soldAs()}. */
    @Nested
    @DisplayName("Method soldAs() behaves correctly")
    class SoldAs {
        /** An item that teaches nothing is still locked as itself. */
        @Test
        void soldAsIsTheItemItselfWhenItTeachesNothing() {
            assertEquals("a:rock", taught.soldAs("a:rock"));
            assertEquals("a:gem", taught.soldAs("a:chip"));
        }
    }

    /** Cases for {@code canBuy()}. */
    @Nested
    @DisplayName("Method canBuy() behaves correctly")
    class CanBuy {
        /** Only an item with a value that can be learned can be bought. */
        @Test
        void canBuyNeedsAValueAndSomethingToLearn() {
            assertTrue(taught.canBuy("a:gem"));
            assertFalse(taught.canBuy("a:rock"));
            assertFalse(taught.canBuy("a:none"));
        }
    }
}
