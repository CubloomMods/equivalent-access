package com.equivalentaccess.features.estate.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BuyHoldingUseCase}. */
class BuyHoldingUseCaseTest {
    /** The buyer's copper. */
    private long balance = 1_000;

    /** A wallet over the balance. */
    private final WalletGateway wallet =
            new WalletGateway() {
                /** Takes from the balance when it is enough. */
                @Override
                public boolean tryCharge(long copper) {
                    if (balance < copper) return false;
                    balance -= copper;
                    return true;
                }

                /** Adds to what is kept. */
                @Override
                public boolean add(long copper) {
                    balance += copper;
                    return true;
                }
            };

    /** What the buyer owns. */
    private final FakeEstate estate = new FakeEstate();

    /** The usual buying numbers, with an hour of storage. */
    private final IncomeSettingsRepository settings = () -> new IncomeSettingsEntity(0, 60);

    /** Stores capped at an hour. */
    private final HoldingStoresService stores =
            new HoldingStoresService(() -> new IncomeSettingsEntity(0, 60));

    /** One holding that doubles in price. */
    private final HoldingRepository holdings =
            () -> List.of(new HoldingEntity("g", "G", "i", 100, 60, 2));

    /** Buys and says why it was refused. */
    private Optional<Enums.FailureReason> buy(String id) {
        return new BuyHoldingUseCase(holdings, stores, settings)
                .execute(
                        new BuyHoldingParams(
                                id, Enums.BuyAmount.ONE, estate, wallet, balance, 1_200))
                .map(Failure::reason);
    }

    /** Buys that many and says why it was refused. */
    private Optional<Enums.FailureReason> buy(Enums.BuyAmount amount) {
        return new BuyHoldingUseCase(holdings, stores, settings)
                .execute(new BuyHoldingParams("g", amount, estate, wallet, balance, 1_200))
                .map(Failure::reason);
    }

    /** Buys, when at most three can be owned. */
    private Optional<Enums.FailureReason> buyLimited(Enums.BuyAmount amount) {
        HoldingEntity limited =
                new HoldingEntity(
                        "g",
                        "G",
                        "i",
                        100,
                        60,
                        2,
                        List.of(),
                        Optional.empty(),
                        Optional.empty(),
                        Optional.of(3));
        return new BuyHoldingUseCase(() -> List.of(limited), stores, settings)
                .execute(new BuyHoldingParams("g", amount, estate, wallet, balance, 1_200))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Ten buys only the two that are left, for their price. */
        @Test
        void executeBuysOnlyTheRoomLeftInBulk() {
            estate.add("g", 1);

            assertEquals(Optional.empty(), buyLimited(Enums.BuyAmount.BULK));
            assertEquals(400, balance);
            assertEquals(3, estate.owned("g"));
        }

        /** A rich player still stops at the maximum. */
        @Test
        void executeStopsAllAtTheMaximum() {
            balance = 1_000_000;

            assertEquals(Optional.empty(), buyLimited(Enums.BuyAmount.ALL));
            assertEquals(3, estate.owned("g"));
        }

        /** Also when the pack lowered the maximum below what is owned. */
        @Test
        void executeRefusesEveryAmountAtTheMaximum() {
            estate.add("g", 5);

            for (Enums.BuyAmount amount : Enums.BuyAmount.values()) {
                assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buyLimited(amount));
            }
            assertEquals(1_000, balance);
            assertEquals(5, estate.owned("g"));
        }

        /** Each owned holding raises the next price. */
        @Test
        void executeChargesTheGrownPriceAndAddsTheHolding() {
            estate.add("g", 1);

            assertEquals(Optional.empty(), buy("g"));
            assertEquals(800, balance);
            assertEquals(2, estate.owned("g"));
        }

        /** What the old number earned is kept at the old rate. */
        @Test
        void executeSettlesTheStoreBeforeTheNumberChanges() {
            estate.add("g", 1);
            estate.store("g", new StoredIncomeEntity(0, 0, 60));

            buy("g");

            assertEquals(60, estate.stores.get("g").copper());
        }

        /** 100, 200, 400 and so on: ten cost exactly what ten single buys would. */
        @Test
        void executeBuysTenForTheSumOfTheirPrices() {
            balance = 102_300;

            assertEquals(Optional.empty(), buy(Enums.BuyAmount.BULK));
            assertEquals(0, balance);
            assertEquals(10, estate.owned("g"));
            assertEquals(List.of(10), estate.added);
        }

        /** Ten is all or nothing. */
        @Test
        void executeBuysNoneOfTenWhenOneOfThemIsOutOfReach() {
            balance = 102_299;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy(Enums.BuyAmount.BULK));
            assertEquals(102_299, balance);
            assertEquals(0, estate.owned("g"));
            assertEquals(List.of(), estate.added);
        }

        /** The total would stop at the most copper, which is less than the ten cost. */
        @Test
        void executeRefusesTenThatCostMoreThanTheMostCopper() {
            balance = Constants.Income.MOST_COPPER;
            long quarter = Constants.Income.MOST_COPPER / 4;
            var use =
                    new BuyHoldingUseCase(
                            () -> List.of(new HoldingEntity("g", "G", "i", quarter, 1, 1)),
                            stores,
                            settings);

            var refused =
                    use.execute(
                            new BuyHoldingParams(
                                    "g", Enums.BuyAmount.BULK, estate, wallet, balance, 1_200));

            assertEquals(
                    Optional.of(Enums.FailureReason.CANNOT_AFFORD), refused.map(Failure::reason));
            assertEquals(Constants.Income.MOST_COPPER, balance);
            assertEquals(0, estate.owned("g"));
        }

        /** One price is held at the most copper on purpose, so it is still for sale. */
        @Test
        void executeSellsOneAtTheMostCopper() {
            balance = Constants.Income.MOST_COPPER;
            var use =
                    new BuyHoldingUseCase(
                            () ->
                                    List.of(
                                            new HoldingEntity(
                                                    "g",
                                                    "G",
                                                    "i",
                                                    Constants.Income.MOST_COPPER,
                                                    1,
                                                    1)),
                            stores,
                            settings);

            var refused =
                    use.execute(
                            new BuyHoldingParams(
                                    "g", Enums.BuyAmount.ONE, estate, wallet, balance, 1_200));

            assertEquals(Optional.empty(), refused);
            assertEquals(0, balance);
            assertEquals(1, estate.owned("g"));
        }

        /** All stops at the last one the balance reaches. */
        @Test
        void executeBuysAllTheBalanceReaches() {
            buy(Enums.BuyAmount.ALL);

            assertEquals(3, estate.owned("g"));
            assertEquals(300, balance);
        }

        /** Prices start from what is already owned. */
        @Test
        void executeBuysAllFromTheCurrentPrice() {
            estate.add("g", 1);

            buy(Enums.BuyAmount.ALL);

            assertEquals(3, estate.owned("g"));
            assertEquals(400, balance);
        }

        /** All with too little for one is a refusal. */
        @Test
        void executeRefusesAllWhenNotOneIsAffordable() {
            balance = 99;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy(Enums.BuyAmount.ALL));
        }

        /** A free holding must not loop for ever. */
        @Test
        void executeStopsAllAtTheMostPerPurchase() {
            new BuyHoldingUseCase(
                            () -> List.of(new HoldingEntity("g", "G", "i", 0, 1, 1)),
                            stores,
                            settings)
                    .execute(
                            new BuyHoldingParams(
                                    "g", Enums.BuyAmount.ALL, estate, wallet, 0, 1_200));

            assertEquals(Constants.Income.DEFAULT_MOST_PER_PURCHASE, estate.owned("g"));
        }

        /** No holding without payment. */
        @Test
        void executeChangesNothingWhenThePlayerCannotAffordIt() {
            balance = 99;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy("g"));
            assertEquals(0, estate.owned("g"));
        }

        /** A client can ask for a holding the pack removed. */
        @Test
        void executeReportsAnUnknownHolding() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), buy("x"));
            assertEquals(1_000, balance);
        }
    }
}
