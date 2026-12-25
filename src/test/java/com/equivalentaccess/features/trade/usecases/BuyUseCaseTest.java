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

class BuyUseCaseTest {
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
                                    Copper.of(1),
                                    "a:slab",
                                    Copper.of(1, 2),
                                    "a:third",
                                    Copper.of(1, 3)),
                    () -> new EconomySettings(100, 75));

    private final BuyUseCase buy = new BuyUseCase(prices);

    private BuyResult bought(String id, int wanted, int room) {
        return buy.execute(new BuyParams(id, wanted, room, account));
    }

    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        @Test
        void executeChargesForWhatWasAsked() {
            learned.add("a:gem");
            balance = 1_000;

            assertEquals(3, bought("a:gem", 3, 64).count());
            assertEquals(700, balance);
        }

        @Test
        void executeBuysAsManyAsCanBePaidAndFit() {
            learned.add("a:gem");
            balance = 450;

            assertEquals(4, bought("a:gem", 64, 64).count());
            assertEquals(50, balance);

            balance = 1_000;
            assertEquals(2, bought("a:gem", 64, 2).count());
        }

        @Test
        void executeSpendsAnExactBalance() {
            learned.add("a:gem");
            balance = 100;

            assertEquals(1, bought("a:gem", 1, 64).count());
            assertEquals(0, balance);
        }

        @Test
        void executeOfAnUnlearnedItemChargesNothing() {
            balance = 500;

            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_LEARNED), bought("a:gem", 1, 64).failure());
            assertEquals(500, balance);
        }

        @Test
        void executeOfAnItemThatLostItsValueChargesNothing() {
            learned.add("a:gone");
            balance = 500;

            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_TRADABLE),
                    bought("a:gone", 1, 64).failure());
        }

        @Test
        void executeWithoutRoomOrMoneyChargesNothing() {
            learned.add("a:gem");
            balance = 99;

            assertEquals(Failure.of(Enums.FailureReason.NO_ROOM), bought("a:gem", 1, 0).failure());
            assertEquals(
                    Failure.of(Enums.FailureReason.CANNOT_AFFORD),
                    bought("a:gem", 1, 64).failure());
            assertEquals(99, balance);
        }

        @Test
        void executeRoundsTheWholePurchaseOnce() {
            learned.add("a:slab");
            balance = 32;

            assertEquals(64, bought("a:slab", 64, 64).count());
            assertEquals(0, balance);
        }

        @Test
        void executeBuysAsManyThirdsAsTheRoundedTotalAllows() {
            learned.add("a:third");
            balance = 1;

            assertEquals(3, bought("a:third", 64, 64).count());
            assertEquals(0, balance);
        }

        @Test
        void executeNeverEarnsByReselling() {
            learned.add("a:dust");
            balance = 64;
            SellUseCase sell = new SellUseCase(prices);

            bought("a:dust", 64, 64);
            for (int i = 0; i < 64; i++) {
                sell.execute(
                        new SellParams(
                                new TradeStack("a:dust", 1, 0, 0, false, List.of()),
                                false,
                                account));
            }

            assertTrue(balance <= 64);
        }
    }
}
