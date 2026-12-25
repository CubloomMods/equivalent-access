package com.equivalentaccess.features.trade.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.account.Account;
import com.equivalentaccess.features.account.AccountData;
import com.equivalentaccess.features.trade.domain.TradeStack;
import com.equivalentaccess.features.value.domain.EconomySettings;
import com.equivalentaccess.features.value.domain.PriceList;
import com.equivalentaccess.shared.money.Copper;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class SellUseCaseTest {
    private long balance;
    private final Set<String> learned = new HashSet<>();
    private Set<String> favourites = new HashSet<>();
    private Set<String> locked = new HashSet<>();
    private final Account account =
            new Account(
                    new AccountData() {
                        @Override
                        public long balance() {
                            return balance;
                        }

                        @Override
                        public void setBalance(long copper) {
                            balance = copper;
                        }

                        @Override
                        public Set<String> learned() {
                            return learned;
                        }

                        @Override
                        public void addLearned(Set<String> itemIds) {
                            learned.addAll(itemIds);
                        }

                        @Override
                        public Set<String> favourites() {
                            return favourites;
                        }

                        @Override
                        public void setFavourites(Set<String> itemIds) {
                            favourites = itemIds;
                        }

                        @Override
                        public Set<String> locked() {
                            return locked;
                        }

                        @Override
                        public void setLocked(Set<String> itemIds) {
                            locked = itemIds;
                        }
                    });
    private final PriceList prices =
            new PriceList(
                    () ->
                            Map.of(
                                    "a:gem",
                                    Copper.of(100),
                                    "a:pick",
                                    Copper.of(300),
                                    "a:box",
                                    Copper.of(40),
                                    "a:dust",
                                    Copper.of(1)),
                    () -> new EconomySettings(100, 75));

    private final SellUseCase sell = new SellUseCase(prices);

    private static TradeStack plain(String id, int count) {
        return new TradeStack(id, count, 0, 0, false, List.of());
    }

    private static TradeStack box(int count, TradeStack... inside) {
        return new TradeStack("a:box", count, 0, 0, false, List.of(inside));
    }

    private SellResult sold(TradeStack stack, boolean confirmed) {
        return sell.execute(new SellParams(stack, confirmed, account));
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeSellsAPlainStackAtOnceAndTeachesIt() {
            SellResult result = sold(plain("a:gem", 3), false);

            assertTrue(result.failure().isEmpty());
            assertEquals(225, balance);
            assertEquals(Set.of("a:gem"), learned);
        }

        @Test
        void executeRoundsTheWholeStackUpOnce() {
            sold(plain("a:dust", 5), false);

            assertEquals(4, balance);
        }

        @Test
        void executeOfALockedItemChangesNothing() {
            locked.add("a:gem");

            SellResult result = sold(plain("a:gem", 1), true);

            assertEquals(Failure.of(Enums.FailureReason.ITEM_LOCKED), result.failure());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        @Test
        void executeRefusesALockedContentBeforeAskingToConfirm() {
            locked.add("a:gem");

            SellResult result = sold(box(1, plain("a:gem", 1)), false);

            assertEquals(Failure.of(Enums.FailureReason.ITEM_LOCKED), result.failure());
        }

        @Test
        void executeOfAnItemLockedByItselfChangesNothing() {
            TradeStack gem = new TradeStack("a:gem", 1, 0, 0, false, List.of(), false, true);

            SellResult result = sold(gem, true);

            assertEquals(Failure.of(Enums.FailureReason.ITEM_LOCKED), result.failure());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        @Test
        void executeOfAnItemHoldingThingsChangesNothingEvenWhenConfirmed() {
            TradeStack bag =
                    new TradeStack(
                            "a:gem", 1, 0, 0, false, List.of(), false, false, Enums.Holding.HOLDS);

            SellResult result = sold(box(1, bag), true);

            assertEquals(Failure.of(Enums.FailureReason.HOLDS_ITEMS), result.failure());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        @Test
        void executeOfAnUncheckableItemSellsOnlyWhenConfirmed() {
            TradeStack bag =
                    new TradeStack(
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

        @Test
        void executeOfAnItemWithoutValueChangesNothing() {
            SellResult result = sold(plain("a:rock", 1), true);

            assertEquals(Failure.of(Enums.FailureReason.NOT_TRADABLE), result.failure());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        @Test
        void executeWaitsForConfirmationOfAWornItem() {
            TradeStack worn = new TradeStack("a:pick", 1, 50, 100, false, List.of());

            SellResult asked = sold(worn, false);

            assertEquals(Failure.of(Enums.FailureReason.NOT_CONFIRMED), asked.failure());
            assertEquals(113, asked.quote().total());
            assertEquals(0, balance);

            assertTrue(sold(worn, true).failure().isEmpty());
            assertEquals(113, balance);
        }

        @Test
        void executeWaitsForConfirmationOfAnAlteredItemAndAContainer() {
            TradeStack enchanted = new TradeStack("a:pick", 1, 100, 100, true, List.of());

            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_CONFIRMED),
                    sold(enchanted, false).failure());
            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_CONFIRMED),
                    sold(box(1, plain("a:gem", 1)), false).failure());
        }

        @Test
        void executePaysAndTeachesEverythingInside() {
            SellResult result = sold(box(2, plain("a:gem", 4), box(1, plain("a:dust", 1))), true);

            assertEquals(2 * (30 + 300 + 30 + 1), result.quote().total());
            assertEquals(Set.of("a:box", "a:gem", "a:dust"), learned);
        }

        @Test
        void executeWithAnUnpricedContentChangesNothingAndNamesIt() {
            SellResult result = sold(box(1, plain("a:gem", 1), plain("a:rock", 1)), true);

            assertEquals(Failure.of(Enums.FailureReason.CONTENT_NOT_TRADABLE), result.failure());
            assertEquals(Set.of("a:rock"), result.quote().untradable());
            assertEquals(0, balance);
            assertTrue(learned.isEmpty());
        }

        @Test
        void executeSellsContentsAtTheDeepestAllowedLevel() {
            TradeStack stack = plain("a:gem", 1);
            for (int i = 0; i < 7; i++) stack = box(1, stack);

            assertTrue(sold(stack, true).failure().isEmpty());
        }

        @Test
        void executePaysEachOfAWornStack() {
            sold(new TradeStack("a:pick", 2, 50, 100, false, List.of()), true);

            assertEquals(225, balance);
        }

        @Test
        void executeOfAHugeStackStaysAtTheLargestAmount() {
            balance = Long.MAX_VALUE - 1;

            sold(plain("a:gem", Integer.MAX_VALUE), false);

            assertEquals(Long.MAX_VALUE, balance);
        }

        @Test
        void executeRefusesContentsNestedTooDeep() {
            TradeStack stack = plain("a:gem", 1);
            for (int i = 0; i < 8; i++) stack = box(1, stack);

            assertEquals(
                    Failure.of(Enums.FailureReason.CONTENT_NOT_TRADABLE),
                    sold(stack, true).failure());
        }
    }
}
