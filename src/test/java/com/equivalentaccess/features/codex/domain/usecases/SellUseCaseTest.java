package com.equivalentaccess.features.codex.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.DataKeyEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.FixedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.TableRuleEntity;
import com.equivalentaccess.features.economy.domain.entities.TextReadEntity;
import com.equivalentaccess.features.economy.domain.repositories.AccountRepository;
import com.equivalentaccess.features.economy.domain.services.PriceListService;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SellUseCase}. */
class SellUseCaseTest {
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

    /** The seller's money. */
    private long balance;

    /** The items the seller learned. */
    private final Set<String> learned = new HashSet<>();

    /** The seller's pins. */
    private Set<String> favourites = new HashSet<>();

    /** The seller's locks. */
    private Set<String> locked = new HashSet<>();

    private final AccountEntity account =
            new AccountEntity(
                    new AccountRepository() {
                        /** The test's money. */
                        @Override
                        public long balance() {
                            return balance;
                        }

                        /** Keeps the balance. */
                        @Override
                        public void setBalance(long amount) {
                            balance = amount;
                        }

                        /** The test's learned items. */
                        @Override
                        public Set<String> learned() {
                            return learned;
                        }

                        /** Adds learned items. */
                        @Override
                        public void addLearned(Set<String> itemIds) {
                            learned.addAll(itemIds);
                        }

                        /** The test's pins. */
                        @Override
                        public Set<String> favourites() {
                            return favourites;
                        }

                        /** Keeps the pins. */
                        @Override
                        public void setFavourites(Set<String> itemIds) {
                            favourites = itemIds;
                        }

                        /** The test's locks. */
                        @Override
                        public Set<String> locked() {
                            return locked;
                        }

                        /** Keeps the locks. */
                        @Override
                        public void setLocked(Set<String> itemIds) {
                            locked = itemIds;
                        }
                    });

    /** Values for a few test items. */
    private final PriceListService prices =
            new PriceListService(
                    priced(
                            Map.of(
                                    "a:gem",
                                    AmountEntity.of(100),
                                    "a:pick",
                                    AmountEntity.of(300),
                                    "a:box",
                                    AmountEntity.of(40),
                                    "a:dust",
                                    AmountEntity.of(1),
                                    "a:slag",
                                    AmountEntity.of(8),
                                    "a:chip",
                                    AmountEntity.of(4)),
                            Map.of("a:slag", Optional.empty(), "a:chip", Optional.of("a:gem"))),
                    () -> new EconomySettingsEntity(75));

    /** Sells at those values. */
    private final SellUseCase sell = new SellUseCase(prices);

    /** A stack with nothing special about it. */
    private static TradeStackEntity plain(String id, int count) {
        return new TradeStackEntity(id, count, 0, 0, false, List.of());
    }

    /** A box with these inside. */
    private static TradeStackEntity box(int count, TradeStackEntity... inside) {
        return new TradeStackEntity("a:box", count, 0, 0, false, List.of(inside));
    }

    /** Sells, with or without the confirmation. */
    private SellResult sold(TradeStackEntity stack, boolean confirmed) {
        return sell.execute(new SellParams(stack, confirmed, account));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** A stand-in of an item that can be bought sells without a question. */
        @Test
        void executeSellsAStandInAtOnce() {
            assertTrue(sold(plain("a:chip", 1), false).failure().isEmpty());
        }

        /** An ordinary stack is paid and learned without a question. */
        @Test
        void executeSellsAPlainStackAtOnceAndTeachesIt() {
            SellResult result = sold(plain("a:gem", 3), false);

            assertTrue(result.failure().isEmpty());
            assertEquals(225, balance);
            assertEquals(Set.of("a:gem"), learned);
        }

        /** With no room for the whole price, the item is neither paid for nor learned. */
        @Test
        void executeWithAFullBalanceChangesNothing() {
            balance = Long.MAX_VALUE - 10;

            SellResult result = sold(plain("a:gem", 3), false);

            assertEquals(Failure.of(Enums.FailureReason.NO_ROOM), result.failure());
            assertEquals(Long.MAX_VALUE - 10, balance);
            assertTrue(learned.isEmpty());
        }

        /** Fractions of a stack are rounded up once. */
        @Test
        void executeRoundsTheWholeStackUpOnce() {
            sold(plain("a:dust", 5), false);

            assertEquals(4, balance);
        }

        /** A locked item is neither taken nor learned. */
        @Test
        void executeOfALockedItemChangesNothing() {
            locked.add("a:gem");

            SellResult result = sold(plain("a:gem", 1), true);

            assertEquals(Failure.of(Enums.FailureReason.ITEM_LOCKED), result.failure());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        /** A lock inside refuses the sale before any question. */
        @Test
        void executeRefusesALockedContentBeforeAskingToConfirm() {
            locked.add("a:gem");

            SellResult result = sold(box(1, plain("a:gem", 1)), false);

            assertEquals(Failure.of(Enums.FailureReason.ITEM_LOCKED), result.failure());
        }

        /** A lock put on the single item also protects it. */
        @Test
        void executeOfAnItemLockedByItselfChangesNothing() {
            TradeStackEntity gem =
                    new TradeStackEntity("a:gem", 1, 0, 0, false, List.of(), false, true);

            SellResult result = sold(gem, true);

            assertEquals(Failure.of(Enums.FailureReason.ITEM_LOCKED), result.failure());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        /** A container with things in it is refused even after a yes. */
        @Test
        void executeOfAnItemHoldingThingsChangesNothingEvenWhenConfirmed() {
            TradeStackEntity bag =
                    new TradeStackEntity(
                            "a:gem", 1, 0, 0, false, List.of(), false, false, Enums.Holding.HOLDS);

            SellResult result = sold(box(1, bag), true);

            assertEquals(Failure.of(Enums.FailureReason.HOLDS_ITEMS), result.failure());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        /** What cannot be checked sells only after a yes. */
        @Test
        void executeOfAnUncheckableItemSellsOnlyWhenConfirmed() {
            TradeStackEntity bag =
                    new TradeStackEntity(
                            "a:gem",
                            1,
                            0,
                            0,
                            false,
                            List.of(),
                            false,
                            false,
                            Enums.Holding.UNKNOWN);

            assertEquals(Failure.of(Enums.FailureReason.NOT_CONFIRMED), sold(bag, false).failure());
            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_CONFIRMED),
                    sold(box(1, bag), false).failure());
            assertTrue(sold(bag, true).failure().isEmpty());
        }

        /** An item without a value is refused. */
        @Test
        void executeOfAnItemWithoutValueChangesNothing() {
            SellResult result = sold(plain("a:rock", 1), true);

            assertEquals(Failure.of(Enums.FailureReason.NOT_TRADABLE), result.failure());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        /** A worn item waits for a yes. */
        @Test
        void executeWaitsForConfirmationOfAWornItem() {
            TradeStackEntity worn = new TradeStackEntity("a:pick", 1, 50, 100, false, List.of());

            SellResult asked = sold(worn, false);

            assertEquals(Failure.of(Enums.FailureReason.NOT_CONFIRMED), asked.failure());
            assertEquals(113, asked.quote().total());
            assertEquals(0, balance);

            assertTrue(sold(worn, true).failure().isEmpty());
            assertEquals(113, balance);
        }

        /** Enchanted items and containers wait for a yes. */
        @Test
        void executeWaitsForConfirmationOfAnAlteredItemAndAContainer() {
            TradeStackEntity enchanted =
                    new TradeStackEntity("a:pick", 1, 100, 100, true, List.of());

            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_CONFIRMED),
                    sold(enchanted, false).failure());
            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_CONFIRMED),
                    sold(box(1, plain("a:gem", 1)), false).failure());
        }

        /** The whole tree of contents is paid and learned. */
        @Test
        void executePaysAndTeachesEverythingInside() {
            SellResult result = sold(box(2, plain("a:gem", 4), box(1, plain("a:dust", 1))), true);

            assertEquals(2 * (30 + 300 + 30 + 1), result.quote().total());
            assertEquals(Set.of("a:box", "a:gem", "a:dust"), learned);
        }

        /** One unpriced thing inside stops the sale and is named. */
        @Test
        void executeWithAnUnpricedContentChangesNothingAndNamesIt() {
            SellResult result = sold(box(1, plain("a:gem", 1), plain("a:rock", 1)), true);

            assertEquals(Failure.of(Enums.FailureReason.CONTENT_NOT_TRADABLE), result.failure());
            assertEquals(Set.of("a:rock"), result.quote().untradable());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        /** Seven levels of boxes still sell. */
        @Test
        void executeSellsContentsAtTheDeepestAllowedLevel() {
            TradeStackEntity stack = plain("a:gem", 1);
            for (int i = 0; i < 7; i++) stack = box(1, stack);

            assertTrue(sold(stack, true).failure().isEmpty());
        }

        /** Wear lowers the price of every item in the stack. */
        @Test
        void executePaysEachOfAWornStack() {
            sold(new TradeStackEntity("a:pick", 2, 50, 100, false, List.of()), true);

            assertEquals(225, balance);
        }

        /** A balance never wraps past the largest amount. */
        @Test
        void executeOfAHugeStackIsRefusedWhenItDoesNotFit() {
            balance = Long.MAX_VALUE - 1;

            SellResult result = sold(plain("a:gem", Integer.MAX_VALUE), false);

            assertEquals(Failure.of(Enums.FailureReason.NO_ROOM), result.failure());
            assertEquals(Long.MAX_VALUE - 1, balance);
        }

        /** Eight levels of boxes are refused. */
        @Test
        void executeRefusesContentsNestedTooDeep() {
            TradeStackEntity stack = plain("a:gem", 1);
            for (int i = 0; i < 8; i++) stack = box(1, stack);

            assertEquals(
                    Failure.of(Enums.FailureReason.CONTENT_NOT_TRADABLE),
                    sold(stack, true).failure());
        }

        /** What cannot be bought back is kept until a yes. */
        @Test
        void executeAsksBeforeSellingWhatCannotBeBoughtBack() {
            SellResult asked = sold(plain("a:slag", 2), false);

            assertEquals(Failure.of(Enums.FailureReason.NOT_CONFIRMED), asked.failure());
            assertEquals(0, balance);
        }

        /** An item that teaches nothing is paid after a yes and not learned. */
        @Test
        void executeSellsAnItemThatTeachesNothing() {
            SellResult result = sold(plain("a:slag", 2), true);

            assertTrue(result.failure().isEmpty());
            assertEquals(12, balance);
            assertEquals(Set.of(), learned);
        }

        /** Inside a container it is paid too, and only the rest is learned. */
        @Test
        void executeLearnsOnlyWhatTeachesInsideAContainer() {
            SellResult result = sold(box(1, plain("a:slag", 1), plain("a:chip", 1)), true);

            assertTrue(result.failure().isEmpty());
            assertEquals(Set.of("a:box", "a:gem"), learned);
        }

        /** A lock holds although the item teaches nothing, alone or in a container. */
        @Test
        void executeRefusesALockedItemThatTeachesNothing() {
            locked.add("a:slag");

            assertTrue(sold(plain("a:slag", 1), false).failure().isPresent());
            assertTrue(sold(box(1, plain("a:slag", 1)), true).failure().isPresent());
            assertEquals(0, balance);
        }

        /** Locking the item taught holds back what stands for it too. */
        @Test
        void executeRefusesAStandInOfALockedItem() {
            locked.add("a:gem");

            assertTrue(sold(plain("a:chip", 1), false).failure().isPresent());
            assertEquals(0, balance);
        }

        /** A variant of an item without a value is sold by its own price only. */
        @Test
        void executeSellsAListedVariantAndRefusesAnother() {
            DataKeyEntity spell = new DataKeyEntity("a:spell", Optional.empty());
            SellUseCase variants =
                    new SellUseCase(
                            new PriceListService(
                                    new FixedValuesEntity(
                                            Map.of(
                                                    "a:tome",
                                                    new ItemValueEntity(
                                                            Optional.empty(),
                                                            Optional.empty(),
                                                            Optional.empty(),
                                                            List.of(
                                                                    new TableRuleEntity(
                                                                            spell,
                                                                            Map.of(
                                                                                    "fire",
                                                                                    AmountEntity.of(
                                                                                            100))))))),
                                    () -> new EconomySettingsEntity(75)));
            TradeStackEntity fire =
                    plain("a:tome", 1).withData(Map.of(spell, new TextReadEntity("a:fire")));

            assertTrue(variants.execute(new SellParams(fire, true, account)).failure().isEmpty());
            assertTrue(
                    variants.execute(new SellParams(plain("a:tome", 1), false, account))
                            .failure()
                            .isPresent());
            assertEquals(75, balance);
        }
    }
}
