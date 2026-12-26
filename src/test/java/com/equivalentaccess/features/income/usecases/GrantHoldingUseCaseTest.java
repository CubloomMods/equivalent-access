package com.equivalentaccess.features.income.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingRepository;
import com.equivalentaccess.features.income.domain.HoldingStores;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.StoredIncome;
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
    private final HoldingStores stores = new HoldingStores(() -> new IncomeSettings(0, 60));

    /** One holding to grant. */
    private final HoldingRepository holdings =
            () -> List.of(new Holding("g", "G", "i", 100, 60, 2));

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
        }

        /** A deed must not back-date the new one's income. */
        @Test
        void executeSettlesTheStoreBeforeTheNumberChanges() {
            new GrantHoldingUseCase(holdings, stores)
                    .execute(new GrantHoldingParams("g", estate, 1_200));

            assertEquals(new StoredIncome(0, 1_200), estate.stores.get("g"));
        }

        /** The deed must be kept. */
        @Test
        void executeAddsNothingForAnUnknownHolding() {
            assertEquals(
                    Optional.empty(),
                    new GrantHoldingUseCase(holdings, stores)
                            .execute(new GrantHoldingParams("x", estate, 1_200)));
            assertEquals(0, estate.totalOwned());
        }
    }
}
