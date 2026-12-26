package com.equivalentaccess.features.income.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.StoredIncome;
import com.equivalentaccess.shared.economy.Wallet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link BuyGeneratorUseCase}. */
class BuyGeneratorUseCaseTest {
    /** The buyer's copper. */
    private long balance = 1_000;

    /** A wallet over the balance. */
    private final Wallet wallet =
            new Wallet() {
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

    /** Stores capped at an hour. */
    private final Holdings holdings = new Holdings(() -> new IncomeSettings(0, 20, 60));

    /** One generator that doubles in price. */
    private final GeneratorRepository generators =
            () -> List.of(new Generator("g", "G", "i", 100, 60, 2));

    /** Buys and says why it was refused. */
    private Optional<Enums.FailureReason> buy(String id) {
        return new BuyGeneratorUseCase(generators, holdings)
                .execute(new BuyGeneratorParams(id, estate, wallet, 1_200))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Each owned generator raises the next price. */
        @Test
        void executeChargesTheGrownPriceAndAddsTheGenerator() {
            estate.add("g");

            assertEquals(Optional.empty(), buy("g"));
            assertEquals(800, balance);
            assertEquals(2, estate.owned("g"));
        }

        /** What the old number earned is kept at the old rate. */
        @Test
        void executeSettlesTheStoreBeforeTheNumberChanges() {
            estate.add("g");
            estate.store("g", new StoredIncome(0, 0));

            buy("g");

            assertEquals(60, estate.stores.get("g").copper());
        }

        /** No generator without payment. */
        @Test
        void executeChangesNothingWhenThePlayerCannotAffordIt() {
            balance = 99;

            assertEquals(Optional.of(Enums.FailureReason.CANNOT_AFFORD), buy("g"));
            assertEquals(0, estate.owned("g"));
        }

        /** A client can ask for a generator the pack removed. */
        @Test
        void executeReportsAnUnknownGenerator() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), buy("x"));
            assertEquals(1_000, balance);
        }
    }
}
