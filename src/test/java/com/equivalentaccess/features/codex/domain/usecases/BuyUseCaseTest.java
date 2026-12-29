package com.equivalentaccess.features.codex.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.codex.domain.entities.TradeStackEntity;
import com.equivalentaccess.features.economy.domain.entities.AccountEntity;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.EconomySettingsEntity;
import com.equivalentaccess.features.economy.domain.entities.FixedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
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

/** Tests of {@link BuyUseCase}. */
class BuyUseCaseTest {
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

    /** The buyer's money. */
    private long balance;

    /** The items the buyer learned. */
    private final Set<String> learned = new HashSet<>();

    /** The buyer's pins. */
    private Set<String> favourites = new HashSet<>();

    /** The buyer's locks. */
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

    /** Prices for a few test items. */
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
                                    "a:slab",
                                    AmountEntity.of(1, 2),
                                    "a:third",
                                    AmountEntity.of(1, 3),
                                    "a:rock",
                                    AmountEntity.of(8)),
                            Map.of("a:rock", Optional.empty())),
                    () -> new EconomySettingsEntity(100, 75));

    /** Buys at those prices. */
    private final BuyUseCase buy = new BuyUseCase(prices);

    /** Buys this many, with room for so many. */
    private BuyResult bought(String id, int wanted, int room) {
        return buy.execute(new BuyParams(id, wanted, room, account));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Exactly the wanted number is bought and charged. */
        @Test
        void executeChargesForWhatWasAsked() {
            learned.add("a:gem");
            balance = 1_000;

            assertEquals(3, bought("a:gem", 3, 64).count());
            assertEquals(700, balance);
        }

        /** A short balance or little room buys fewer. */
        @Test
        void executeBuysAsManyAsCanBePaidAndFit() {
            learned.add("a:gem");
            balance = 450;

            assertEquals(4, bought("a:gem", 64, 64).count());
            assertEquals(50, balance);

            balance = 1_000;
            assertEquals(2, bought("a:gem", 64, 2).count());
        }

        /** A balance that exactly covers a purchase is spent whole. */
        @Test
        void executeSpendsAnExactBalance() {
            learned.add("a:gem");
            balance = 100;

            assertEquals(1, bought("a:gem", 1, 64).count());
            assertEquals(0, balance);
        }

        /** An item never learned cannot be bought. */
        @Test
        void executeOfAnUnlearnedItemChargesNothing() {
            balance = 500;

            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_LEARNED), bought("a:gem", 1, 64).failure());
            assertEquals(500, balance);
        }

        /** A learned item that has no value now cannot be bought. */
        @Test
        void executeOfAnItemThatLostItsValueChargesNothing() {
            learned.add("a:gone");
            balance = 500;

            assertEquals(
                    Failure.of(Enums.FailureReason.NOT_TRADABLE),
                    bought("a:gone", 1, 64).failure());
        }

        /** No room, or too little money, charges nothing. */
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

        /** Fractions are rounded once for the whole purchase. */
        @Test
        void executeRoundsTheWholePurchaseOnce() {
            learned.add("a:slab");
            balance = 32;

            assertEquals(64, bought("a:slab", 64, 64).count());
            assertEquals(0, balance);
        }

        /** The count allows for rounding the total up. */
        @Test
        void executeBuysAsManyThirdsAsTheRoundedTotalAllows() {
            learned.add("a:third");
            balance = 1;

            assertEquals(3, bought("a:third", 64, 64).count());
            assertEquals(0, balance);
        }

        /** Buying and selling back never gains money. */
        @Test
        void executeNeverEarnsByReselling() {
            learned.add("a:dust");
            balance = 64;
            SellUseCase sell = new SellUseCase(prices);

            bought("a:dust", 64, 64);
            for (int i = 0; i < 64; i++) {
                sell.execute(
                        new SellParams(
                                new TradeStackEntity("a:dust", 1, 0, 0, false, List.of()),
                                false,
                                account));
            }

            assertTrue(balance <= 64);
        }

        /** An item learned before it stopped being taught cannot be bought. */
        @Test
        void executeRefusesAnItemThatTeachesNothing() {
            balance = 100;
            learned.add("a:rock");

            BuyResult result = buy.execute(new BuyParams("a:rock", 1, 64, account));

            assertEquals(0, result.count());
            assertEquals(Enums.FailureReason.NOT_TRADABLE, result.failure().orElseThrow().reason());
            assertEquals(100, balance);
        }
    }
}
