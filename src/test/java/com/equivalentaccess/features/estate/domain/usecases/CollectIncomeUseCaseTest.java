package com.equivalentaccess.features.estate.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.economy.account.domain.gateways.WalletGateway;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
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
                            new HoldingEntity("a", "A", "i", 1, 60, 1),
                            new HoldingEntity("b", "B", "i", 1, 90, 1));

    /** Collects under a cap of ten minutes. */
    private final CollectIncomeUseCase collect =
            new CollectIncomeUseCase(
                    holdings, new HoldingStoresService(() -> new IncomeSettingsEntity(0, 10)));

    /** Owns one of each, counted from time 0. */
    @BeforeEach
    void ownBoth() {
        estate.add("a", 1);
        estate.add("b", 1);
        estate.store("a", new StoredIncomeEntity(0, 0, 10));
        estate.store("b", new StoredIncomeEntity(0, 0, 10));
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
            assertEquals(new StoredIncomeEntity(0, 0, 10), estate.stores.get("a"));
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

        /** A click can come before the payment that would pay out a removed cap. */
        @Test
        void executeCollectsUpToTheCapThatWasRemoved() {
            CollectIncomeUseCase uncapped =
                    new CollectIncomeUseCase(
                            holdings,
                            new HoldingStoresService(() -> new IncomeSettingsEntity(0, 0)));

            uncapped.execute(new CollectIncomeParams(Optional.of("a"), estate, wallet, 1_200));

            assertEquals(60, balance);
            assertEquals(new StoredIncomeEntity(0, 1_200, 0), estate.stores.get("a"));
        }

        /** Coins the balance cannot take stay where they are. */
        @Test
        void executeKeepsTheStoreWhenTheBalanceRefuses() {
            open = false;

            assertEquals(Optional.of(Enums.FailureReason.REFUSED), collect(Optional.empty()));
            assertEquals(new StoredIncomeEntity(0, 0, 10), estate.stores.get("a"));
            assertEquals(0, estate.earned());
        }
    }
}
