package com.equivalentaccess.features.estate.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link GrantHoldingUseCase}. */
class GrantHoldingUseCaseTest {

    /** What the player owns. */
    private final FakeEstate estate = new FakeEstate();

    /** Stores capped at an hour. */
    private final HoldingStoresService stores =
            new HoldingStoresService(() -> new IncomeSettingsEntity(0, 60));

    /** One holding to grant. */
    private final HoldingRepository holdings =
            () -> List.of(new HoldingEntity("g", "G", "i", 100, 60, 2));

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Deeds are quest rewards. */
        @Test
        void executeAddsAKnownHoldingForFree() {
            new GrantHoldingUseCase(holdings, stores)
                    .execute(new GrantHoldingParams("g", estate, 1_200));

            assertEquals(1, estate.owned("g"));
            assertEquals(List.of(1), estate.added);
        }

        /** The deed is kept for when the pack allows more. */
        @Test
        void executeAddsNothingAtTheMaximum() {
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
                            Optional.of(1));
            estate.add("g", 1);

            assertEquals(
                    Optional.of(Enums.FailureReason.LIMIT_REACHED),
                    new GrantHoldingUseCase(() -> List.of(limited), stores)
                            .execute(new GrantHoldingParams("g", estate, 1_200))
                            .map(Failure::reason));
            assertEquals(1, estate.owned("g"));
        }

        /** A deed must not back-date the new one's income. */
        @Test
        void executeSettlesTheStoreBeforeTheNumberChanges() {
            new GrantHoldingUseCase(holdings, stores)
                    .execute(new GrantHoldingParams("g", estate, 1_200));

            assertEquals(new StoredIncomeEntity(0, 1_200, 60), estate.stores.get("g"));
        }

        /** The deed must be kept. */
        @Test
        void executeAddsNothingForAnUnknownHolding() {
            assertEquals(
                    Optional.of(Enums.FailureReason.NOT_FOUND),
                    new GrantHoldingUseCase(holdings, stores)
                            .execute(new GrantHoldingParams("x", estate, 1_200))
                            .map(Failure::reason));
            assertEquals(0, estate.totalOwned());
        }
    }
}
