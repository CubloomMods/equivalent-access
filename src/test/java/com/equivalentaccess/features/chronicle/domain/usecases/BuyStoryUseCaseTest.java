package com.equivalentaccess.features.chronicle.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BuyStoryUseCase}. */
class BuyStoryUseCaseTest {
    /** The buyer's money. */
    private long balance = 1_000;

    /** A wallet over the balance. */
    private final WalletGateway wallet =
            new WalletGateway() {
                /** Takes from the balance when it is enough. */
                @Override
                public boolean tryCharge(long amount) {
                    if (balance < amount) return false;
                    balance -= amount;
                    return true;
                }

                /** Adds to what is kept. */
                @Override
                public boolean add(long amount) {
                    balance += amount;
                    return true;
                }
            };

    /** What the buyer owns. */
    private final FakeChronicle chronicle = new FakeChronicle();

    /** The usual buying numbers, with an hour of storage. */
    private final IncomeSettingsRepository settings = () -> new IncomeSettingsEntity(0, 60);

    /** Stores capped at an hour. */
    private final StoryStoresService stores =
            new StoryStoresService(() -> new IncomeSettingsEntity(0, 60));

    /** One story that doubles in price. */
    private final StoryRepository stories =
            () -> List.of(new StoryEntity("g", "G", "i", 100, 60, 2));

    /** Buys and says why it was refused. */
    private Optional<Enums.FailureReason> buy(String id) {
        return new BuyStoryUseCase(stories, stores, settings)
                .execute(
                        new BuyStoryParams(
                                id, Enums.BuyAmount.ONE, chronicle, wallet, balance, 1_200))
                .map(Failure::reason);
    }

    /** Buys that many and says why it was refused. */
    private Optional<Enums.FailureReason> buy(Enums.BuyAmount amount) {
        return new BuyStoryUseCase(stories, stores, settings)
                .execute(new BuyStoryParams("g", amount, chronicle, wallet, balance, 1_200))
                .map(Failure::reason);
    }

    /** Buys, when at most three can be owned. */
    private Optional<Enums.FailureReason> buyLimited(Enums.BuyAmount amount) {
        StoryEntity limited =
                new StoryEntity(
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
        return new BuyStoryUseCase(() -> List.of(limited), stores, settings)
                .execute(new BuyStoryParams("g", amount, chronicle, wallet, balance, 1_200))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Ten buys only the two that are left, for their price. */
        @Test
        void executeBuysOnlyTheRoomLeftInBulk() {
            chronicle.add("g", 1);

            assertEquals(Optional.empty(), buyLimited(Enums.BuyAmount.BULK));
            assertEquals(400, balance);
            assertEquals(3, chronicle.owned("g"));
        }

        /** A rich player still stops at the maximum. */
        @Test
        void executeStopsAllAtTheMaximum() {
            balance = 1_000_000;

            assertEquals(Optional.empty(), buyLimited(Enums.BuyAmount.ALL));
            assertEquals(3, chronicle.owned("g"));
        }

        /** Also when the pack lowered the maximum below what is owned. */
        @Test
        void executeRefusesEveryAmountAtTheMaximum() {
            chronicle.add("g", 5);

            for (Enums.BuyAmount amount : Enums.BuyAmount.values()) {
                assertEquals(Optional.of(Enums.FailureReason.LIMIT_REACHED), buyLimited(amount));
            }
            assertEquals(1_000, balance);
            assertEquals(5, chronicle.owned("g"));
        }

        /** Each owned story raises the next price. */
        @Test
        void executeChargesTheGrownPriceAndAddsTheStory() {
            chronicle.add("g", 1);

            assertEquals(Optional.empty(), buy("g"));
            assertEquals(800, balance);
            assertEquals(2, chronicle.owned("g"));
        }

        /** What the old number earned is kept at the old rate. */
        @Test
        void executeSettlesTheStoreBeforeTheNumberChanges() {
            chronicle.add("g", 1);
            chronicle.store("g", new StoredIncomeEntity(0, 0, 60));

            buy("g");

            assertEquals(60, chronicle.stores.get("g").amount());
        }

        /** 100, 200, 400 and so on: ten cost exactly what ten single buys would. */
        @Test
        void executeBuysTenForTheSumOfTheirPrices() {
            balance = 102_300;

            assertEquals(Optional.empty(), buy(Enums.BuyAmount.BULK));
            assertEquals(0, balance);
            assertEquals(10, chronicle.owned("g"));
            assertEquals(List.of(10), chronicle.added);
        }

        /** Ten is all or nothing. */
        @Test
        void executeBuysNoneOfTenWhenOneOfThemIsOutOfReach() {
            balance = 102_299;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy(Enums.BuyAmount.BULK));
            assertEquals(102_299, balance);
            assertEquals(0, chronicle.owned("g"));
            assertEquals(List.of(), chronicle.added);
        }

        /** The total would stop at the most money, which is less than the ten cost. */
        @Test
        void executeRefusesTenThatCostMoreThanTheMostMoney() {
            balance = Constants.Income.MOST_AMOUNT;
            long quarter = Constants.Income.MOST_AMOUNT / 4;
            var use =
                    new BuyStoryUseCase(
                            () -> List.of(new StoryEntity("g", "G", "i", quarter, 1, 1)),
                            stores,
                            settings);

            var refused =
                    use.execute(
                            new BuyStoryParams(
                                    "g", Enums.BuyAmount.BULK, chronicle, wallet, balance, 1_200));

            assertEquals(
                    Optional.of(Enums.FailureReason.CANNOT_AFFORD), refused.map(Failure::reason));
            assertEquals(Constants.Income.MOST_AMOUNT, balance);
            assertEquals(0, chronicle.owned("g"));
        }

        /** One price is held at the most money on purpose, so it is still for sale. */
        @Test
        void executeSellsOneAtTheMostMoney() {
            balance = Constants.Income.MOST_AMOUNT;
            var use =
                    new BuyStoryUseCase(
                            () ->
                                    List.of(
                                            new StoryEntity(
                                                    "g",
                                                    "G",
                                                    "i",
                                                    Constants.Income.MOST_AMOUNT,
                                                    1,
                                                    1)),
                            stores,
                            settings);

            var refused =
                    use.execute(
                            new BuyStoryParams(
                                    "g", Enums.BuyAmount.ONE, chronicle, wallet, balance, 1_200));

            assertEquals(Optional.empty(), refused);
            assertEquals(0, balance);
            assertEquals(1, chronicle.owned("g"));
        }

        /** All stops at the last one the balance reaches. */
        @Test
        void executeBuysAllTheBalanceReaches() {
            buy(Enums.BuyAmount.ALL);

            assertEquals(3, chronicle.owned("g"));
            assertEquals(300, balance);
        }

        /** Prices start from what is already owned. */
        @Test
        void executeBuysAllFromTheCurrentPrice() {
            chronicle.add("g", 1);

            buy(Enums.BuyAmount.ALL);

            assertEquals(3, chronicle.owned("g"));
            assertEquals(400, balance);
        }

        /** All with too little for one is a refusal. */
        @Test
        void executeRefusesAllWhenNotOneIsAffordable() {
            balance = 99;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy(Enums.BuyAmount.ALL));
        }

        /** A free story must not loop for ever. */
        @Test
        void executeStopsAllAtTheMostPerPurchase() {
            new BuyStoryUseCase(
                            () -> List.of(new StoryEntity("g", "G", "i", 0, 1, 1)),
                            stores,
                            settings)
                    .execute(
                            new BuyStoryParams(
                                    "g", Enums.BuyAmount.ALL, chronicle, wallet, 0, 1_200));

            assertEquals(Constants.Income.DEFAULT_MOST_PER_PURCHASE, chronicle.owned("g"));
        }

        /** No story without payment. */
        @Test
        void executeChangesNothingWhenThePlayerCannotAffordIt() {
            balance = 99;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy("g"));
            assertEquals(0, chronicle.owned("g"));
        }

        /** A client can ask for a story the pack removed. */
        @Test
        void executeReportsAnUnknownStory() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), buy("x"));
            assertEquals(1_000, balance);
        }
    }
}
