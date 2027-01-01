package com.equivalentaccess.features.economy.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.DataReadEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.FixedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TextReadEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link PriceListService}. */
class PriceListServiceTest {
    /** Values for these items, each learned as itself unless said otherwise. */
    private static FixedValuesEntity priced(
            Map<String, AmountEntity> values, Map<String, Optional<String>> learns) {
        Map<String, ItemValueEntity> items = new HashMap<>();
        values.forEach((id, value) ->
                items.put(
                        id,
                        new ItemValueEntity(
                                Optional.of(value),
                                learns.getOrDefault(id, Optional.of(id)),
                                Optional.empty())));
        learns.forEach((id, taught) ->
                items.putIfAbsent(
                        id, new ItemValueEntity(Optional.empty(), taught, Optional.empty())));
        return new FixedValuesEntity(items);
    }

    /** A gem worth 100, sold at 75%. */
    private final PriceListService prices =
            new PriceListService(
                    priced(Map.of("a:gem", AmountEntity.of(100)), Map.of()),
                    () -> new EconomySettingsEntity(75));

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
        /** Buying costs the value; an unlisted item is free of price. */
        @Test
        void buyPriceIsTheValue() {
            assertEquals(100, prices.buyPrice("a:gem"));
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
                    priced(
                            Map.of(
                                    "a:gem", AmountEntity.of(100),
                                    "a:rock", AmountEntity.of(1),
                                    "a:chip", AmountEntity.of(2)),
                            Map.of(
                                    "a:rock", Optional.empty(),
                                    "a:chip", Optional.of("a:gem"))),
                    () -> new EconomySettingsEntity(75));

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

    /** Cases for {@code lockKey()}. */
    @Nested
    @DisplayName("Method lockKey() behaves correctly")
    class LockKey {
        /** An item that teaches nothing is still locked as itself. */
        @Test
        void lockKeyIsTheItemItselfWhenItTeachesNothing() {
            assertEquals("a:rock", taught.lockKey("a:rock"));
            assertEquals("a:gem", taught.lockKey("a:chip"));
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

    /** Cases for {@code buysBack()}. */
    @Nested
    @DisplayName("Method buysBack() behaves correctly")
    class BuysBack {
        /** What a sale teaches must itself be something that can be bought. */
        @Test
        void buysBackNeedsSomethingTaughtThatCanBeBought() {
            assertTrue(taught.buysBack("a:gem"));
            assertFalse(taught.buysBack("a:rock"));
            assertFalse(taught.buysBack("a:none"));
        }
    }

    /** A tome priced only by what it holds. */
    private final PriceListService variants =
            new PriceListService(
                    new FixedValuesEntity(
                            Map.of(
                                    "a:tome",
                                    new ItemValueEntity(
                                            Optional.empty(),
                                            Optional.of("a:tome"),
                                            Optional.empty(),
                                            List.of(
                                                    new TableRuleEntity(
                                                            SPELL,
                                                            Map.of(
                                                                    "fire",
                                                                    AmountEntity.of(100))))))),
                    () -> new EconomySettingsEntity(75));

    /** The data the tome is priced by. */
    private static final DataKeyEntity SPELL = new DataKeyEntity("a:spell", Optional.empty());

    /** Cases for variants. */
    @Nested
    @DisplayName("Method sellValue() behaves correctly with data")
    class VariantValue {
        /** A listed variant pays its price, less for wear. */
        @Test
        void sellValueOfAVariantAppliesThePercentageAndTheWear() {
            Map<DataKeyEntity, DataReadEntity> fire = Map.of(SPELL, new TextReadEntity("a:fire"));

            assertTrue(variants.hasValue("a:tome", fire));
            assertEquals(AmountEntity.of(75), variants.sellValue("a:tome", fire, 0, 0));
            assertEquals(AmountEntity.of(75, 2), variants.sellValue("a:tome", fire, 1, 2));
        }

        /** Without the data the tome has no value, and it cannot be bought by id. */
        @Test
        void hasValueWithoutTheDataIsFalse() {
            assertFalse(variants.hasValue("a:tome", Map.of()));
            assertFalse(variants.canBuy("a:tome"));
            assertEquals(List.of(SPELL), variants.keys("a:tome"));
        }
    }
}
