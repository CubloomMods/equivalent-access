package com.equivalentaccess.features.surveyor.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.OwnedCompassRepository;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link FinishSearchUseCase}. */
class FinishSearchUseCaseTest {
    /** What the last search found. */
    private Optional<FoundSpotEntity> last = Optional.empty();

    /** Keeps the last spot. */
    private final OwnedCompassRepository owned =
            new OwnedCompassRepository() {
                /** Always. */
                @Override
                public boolean owns(String place) {
                    return true;
                }

                /** Nothing to add. */
                @Override
                public void add(String place) {}

                /** The kept spot. */
                @Override
                public Optional<FoundSpotEntity> lastFound(String place) {
                    return last;
                }

                /** Keeps the spot. */
                @Override
                public void remember(String place, FoundSpotEntity spot) {
                    last = Optional.of(spot);
                }
            };

    /** Finishes a search from the origin with this. */
    private SearchCompassResult finish(Optional<FoundSpotEntity> found) {
        return new FinishSearchUseCase()
                .execute(new FinishSearchParams("p", found, "x:over", 0, 0, owned));
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** A first find is news with its distance, the next one is not. */
        @Test
        void executeReportsNewOnceThenSame() {
            Optional<FoundSpotEntity> spot = Optional.of(new FoundSpotEntity("x:over", 30, 40));

            SearchCompassResult first = finish(spot);

            assertEquals(Enums.SearchOutcome.NEW_PLACE, first.outcome());
            assertEquals(50, first.distance());
            assertEquals(Enums.SearchOutcome.SAME_PLACE, finish(spot).outcome());
        }

        /** A spot of the dimension the player left is neither kept nor measured. */
        @Test
        void executeIgnoresASpotOfAnotherDimension() {
            SearchCompassResult result = finish(Optional.of(new FoundSpotEntity("x:nether", 1, 1)));

            assertEquals(Enums.SearchOutcome.OTHER_DIMENSION, result.outcome());
            assertEquals(Optional.empty(), last);
        }

        /** Finding nothing keeps what was found before. */
        @Test
        void executeKeepsTheLastPlaceWhenNothingIsFound() {
            finish(Optional.of(new FoundSpotEntity("x:over", 1, 1)));
            Optional<FoundSpotEntity> before = last;

            assertEquals(Enums.SearchOutcome.NOTHING, finish(Optional.empty()).outcome());
            assertEquals(before, last);
        }
    }
}
