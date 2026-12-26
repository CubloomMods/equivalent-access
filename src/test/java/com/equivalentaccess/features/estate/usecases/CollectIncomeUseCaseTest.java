package com.equivalentaccess.features.estate.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.estate.domain.Holding;
import com.equivalentaccess.features.estate.domain.HoldingRepository;
import com.equivalentaccess.features.estate.domain.HoldingStores;
import com.equivalentaccess.features.estate.domain.IncomeSettings;
import com.equivalentaccess.features.estate.domain.StoredIncome;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CollectIncomeUseCase}. */
class CollectIncomeUseCaseTest {
    /** The owner's copper. */
    private long balance;

    /** Whether the balance takes more. */
    private boolean open = true;

    /** A wallet over the balance. */
    private final WalletGateway wallet =
            new WalletGateway() {
                /** Nothing is charged here. */
                @Override
                public boolean tryCharge(long copper) {
                    return false;
                }

                /** Adds while open. */
                @Override
                public boolean add(long copper) {
                    if (open) balance += copper;
                    return open;
                }
            };

    /** What the owner has. */
    private final FakeEstate estate = new FakeEstate();

    /** Two holdings paying 60 and 90 a minute. */
    private final HoldingRepository holdings =
            () ->
                    List.of(
                            new Holding("a", "A", "i", 1, 60, 1),
                            new Holding("b", "B", "i", 1, 90, 1));

    /** Collects under a cap of ten minutes. */
    private final CollectIncomeUseCase collect =
            new CollectIncomeUseCase(holdings, new HoldingStores(() -> new IncomeSettings(0, 10)));

    /** Owns one of each, counted from time 0. */
    @BeforeEach
    void ownBoth() {
        estate.add("a");
        estate.add("b");
        estate.store("a", new StoredIncome(0, 0));
        estate.store("b", new StoredIncome(0, 0));
    }

    /** Collects a minute in and says why it was refused. */
    private Optional<Enums.FailureReason> collect(Optional<String> id) {
        return collect.execute(new CollectIncomeParams(id, estate, wallet, 1_200))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** One button takes from every holding. */
        @Test
        void executeCollectsEveryStore() {
            assertEquals(Optional.empty(), collect(Optional.empty()));
            assertEquals(150, balance);
            assertEquals(150, estate.earned());
        }

        /** The other button leaves the rest filling. */
        @Test
        void executeCollectsOnlyTheOneAsked() {
            collect(Optional.of("b"));

            assertEquals(90, balance);
            assertEquals(new StoredIncome(0, 0), estate.stores.get("a"));
        }

        /** A second click right after finds nothing. */
        @Test
        void executePaysNothingTwice() {
            collect(Optional.empty());

            assertEquals(Optional.empty(), collect(Optional.empty()));
            assertEquals(150, balance);
        }

        /** A client can ask for a holding the pack removed. */
        @Test
        void executeReportsAnUnknownHolding() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), collect(Optional.of("x")));
            assertEquals(0, balance);
        }

        /** Coins the balance cannot take stay where they are. */
        @Test
        void executeKeepsTheStoreWhenTheBalanceRefuses() {
            open = false;

            assertEquals(Optional.of(Enums.FailureReason.REFUSED), collect(Optional.empty()));
            assertEquals(new StoredIncome(0, 0), estate.stores.get("a"));
            assertEquals(0, estate.earned());
        }
    }
}
