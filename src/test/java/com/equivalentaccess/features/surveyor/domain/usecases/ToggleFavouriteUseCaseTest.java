package com.equivalentaccess.features.surveyor.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.repositories.FavouritePlacesRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Tests of {@link ToggleFavouriteUseCase}. */
class ToggleFavouriteUseCaseTest {
    /** The marked places. */
    private final Set<String> marked = new HashSet<>();

    /** Favourites over the set above. */
    private final FavouritePlacesRepository favourites =
            new FavouritePlacesRepository() {
                /** Whether it is in the set. */
                @Override
                public boolean isFavourite(String place) {
                    return marked.contains(place);
                }

                /** Adds or removes. */
                @Override
                public void toggle(String place) {
                    if (!marked.remove(place)) marked.add(place);
                }
            };

    /** Toggles a sold place, or one that is not sold. */
    private Optional<Enums.FailureReason> toggle(boolean sold) {
        Optional<PlaceEntity> place =
                sold
                        ? Optional.of(
                                new PlaceEntity(
                                        "p",
                                        List.of("m:a"),
                                        Optional.empty(),
                                        1,
                                        Optional.empty(),
                                        "a"))
                        : Optional.empty();
        return new ToggleFavouriteUseCase()
                .execute(new ToggleFavouriteParams(place, favourites))
                .map(Failure::reason);
    }

    /** Cases for {@code execute()}. */
    @Nested
    @DisplayName("Method execute() behaves correctly")
    class Execute {
        /** Once marks, twice unmarks. */
        @Test
        void executeMarksAndUnmarks() {
            toggle(true);
            assertEquals(Set.of("p"), marked);

            toggle(true);
            assertEquals(Set.of(), marked);
        }

        /** A client cannot store made-up places. */
        @Test
        void executeRefusesAPlaceThatIsNotSold() {
            assertEquals(Optional.of(Enums.FailureReason.NOT_FOUND), toggle(false));
            assertEquals(Set.of(), marked);
        }
    }
}
