package com.equivalentaccess.features.chronicle.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link CollectIncomeUseCase}. */
class CollectIncomeUseCaseTest {
    /** The owner's money. */
    private long balance;

    /** Whether the balance takes more. */
    private boolean open = true;

    /** A wallet over the balance. */
    private final WalletGateway wallet =
            new WalletGateway() {
                /** Nothing is charged here. */
                @Override
                public boolean tryCharge(long amount) {
                    return false;
                }

                /** Adds while open. */
                @Override
                public boolean add(long amount) {
                    if (open) balance += amount;
                    return open;
                }
            };

    /** What the owner has. */
    private final FakeChronicle chronicle = new FakeChronicle();

    /** Two stories paying 60 and 90 a minute. */
    private final StoryRepository stories =
            () ->
                    List.of(
                            new StoryEntity("a", "A", "i", 1, 60, 1),
                            new StoryEntity("b", "B", "i", 1, 90, 1));

    /** Collects under a cap of ten minutes. */
    private final CollectIncomeUseCase collect =
            new CollectIncomeUseCase(
                    stories, new StoryStoresService(() -> new IncomeSettingsEntity(0, 10)));

    /** Owns one of each, counted from time 0. */
    @BeforeEach
    void ownBoth() {
        chronicle.add("a", 1);
        chronicle.add("b", 1);
        chronicle.store("a", new StoredIncomeEntity(0, 0, 10));
        chronicle.store("b", new StoredIncomeEntity(0, 0, 10));
    }

    /** Collects a minute in and says why it was refused. */
    private Optional<Enums.FailureReason> collect(Optional<String> id) {
        return collect.execute(new CollectIncomeParams(id, chronicle, wallet, 1_200))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** One button takes from every story. */
        @Test
        void executeCollectsEveryStore() {
            assertEquals(Optional.empty(), collect(Optional.empty()));
            assertEquals(150, balance);
            assertEquals(150, chronicle.earned());
        }

        /** The other button leaves the rest filling. */
        @Test
        void executeCollectsOnlyTheOneAsked() {
            collect(Optional.of("b"));

            assertEquals(90, balance);
            assertEquals(new StoredIncomeEntity(0, 0, 10), chronicle.stores.get("a"));
        }

        /** A second click right after finds nothing. */
        @Test
        void executePaysNothingTwice() {
            collect(Optional.empty());

            assertEquals(Optional.empty(), collect(Optional.empty()));
            assertEquals(150, balance);
        }

        /** A client can ask for a story the pack removed. */
        @Test
        void executeReportsAnUnknownStory() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), collect(Optional.of("x")));
            assertEquals(0, balance);
        }

        /** A click can come before the payment that would pay out a removed cap. */
        @Test
        void executeCollectsUpToTheCapThatWasRemoved() {
            CollectIncomeUseCase uncapped =
                    new CollectIncomeUseCase(
                            stories, new StoryStoresService(() -> new IncomeSettingsEntity(0, 0)));

            uncapped.execute(new CollectIncomeParams(Optional.of("a"), chronicle, wallet, 1_200));

            assertEquals(60, balance);
            assertEquals(new StoredIncomeEntity(0, 1_200, 0), chronicle.stores.get("a"));
        }

        /** Coins the balance cannot take stay where they are. */
        @Test
        void executeKeepsTheStoreWhenTheBalanceRefuses() {
            open = false;

            assertEquals(Optional.of(Enums.FailureReason.REFUSED), collect(Optional.empty()));
            assertEquals(new StoredIncomeEntity(0, 0, 10), chronicle.stores.get("a"));
            assertEquals(0, chronicle.earned());
        }
    }
}
