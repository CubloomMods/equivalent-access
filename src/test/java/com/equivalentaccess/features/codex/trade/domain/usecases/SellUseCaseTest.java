package com.equivalentaccess.features.codex.trade.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.trade.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.account.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.account.domain.repositories.AccountRepository;
import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.value.domain.services.PriceListService;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link SellUseCase}. */
class SellUseCaseTest {
    /** The seller's copper. */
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
                        /** The test's copper. */
                        @Override
                        public long balance() {
                            return balance;
                        }

                        /** Keeps the balance. */
                        @Override
                        public void setBalance(long copper) {
                            balance = copper;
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
                    () ->
                            Map.of(
                                    "a:gem",
                                    CopperEntity.of(100),
                                    "a:pick",
                                    CopperEntity.of(300),
                                    "a:box",
                                    CopperEntity.of(40),
                                    "a:dust",
                                    CopperEntity.of(1)),
                    () -> new EconomySettingsEntity(100, 75));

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
        /** An ordinary stack is paid and learned without a question. */
        @Test
        void executeSellsAPlainStackAtOnceAndTeachesIt() {
            SellResult result = sold(plain("a:gem", 3), false);

            assertTrue(result.failure().isEmpty());
            assertEquals(225, balance);
            assertEquals(Set.of("a:gem"), learned);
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
        void executeOfAHugeStackStaysAtTheLargestAmount() {
            balance = Long.MAX_VALUE - 1;

            sold(plain("a:gem", Integer.MAX_VALUE), false);

            assertEquals(Long.MAX_VALUE, balance);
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
    }
}
