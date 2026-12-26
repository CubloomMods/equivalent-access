package com.equivalentaccess.features.income.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.StoredIncome;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link GrantGeneratorUseCase}. */
class GrantGeneratorUseCaseTest {

    /** What the player owns. */
    private final FakeEstate estate = new FakeEstate();

    /** Stores capped at an hour. */
    private final Holdings holdings = new Holdings(() -> new IncomeSettings(0, 20, 60));

    /** One generator to grant. */
    private final GeneratorRepository generators =
            () -> List.of(new Generator("g", "G", "i", 100, 60, 2));

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Deeds are quest rewards. */
        @Test
        void executeAddsAKnownGeneratorForFree() {
            new GrantGeneratorUseCase(generators, holdings)
                    .execute(new GrantGeneratorParams("g", estate, 1_200));

            assertEquals(1, estate.owned("g"));
        }

        /** A deed must not back-date the new one's income. */
        @Test
        void executeSettlesTheStoreBeforeTheNumberChanges() {
            new GrantGeneratorUseCase(generators, holdings)
                    .execute(new GrantGeneratorParams("g", estate, 1_200));

            assertEquals(new StoredIncome(0, 1_200), estate.stores.get("g"));
        }

        /** The deed must be kept. */
        @Test
        void executeAddsNothingForAnUnknownGenerator() {
            assertEquals(
                    Optional.empty(),
                    new GrantGeneratorUseCase(generators, holdings)
                            .execute(new GrantGeneratorParams("x", estate, 1_200)));
            assertEquals(0, estate.totalOwned());
        }
    }
}
