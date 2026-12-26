package com.equivalentaccess.features.income.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link GrantGeneratorUseCase}. */
class GrantGeneratorUseCaseTest {

    /** What the player owns. */
    private final FakeEstate estate = new FakeEstate();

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
            new GrantGeneratorUseCase(generators).execute(new GrantGeneratorParams("g", estate));

            assertEquals(1, estate.owned("g"));
        }

        /** The deed must be kept. */
        @Test
        void executeAddsNothingForAnUnknownGenerator() {
            assertEquals(
                    Optional.empty(),
                    new GrantGeneratorUseCase(generators)
                            .execute(new GrantGeneratorParams("x", estate)));
            assertEquals(0, estate.totalOwned());
        }
    }
}
