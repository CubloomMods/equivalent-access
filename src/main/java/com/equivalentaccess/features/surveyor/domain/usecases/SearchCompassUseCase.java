package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import java.util.Optional;

/** Searches for the place of a compass and remembers what it found. */
public final class SearchCompassUseCase {
    /** The outcome of the search; a place the pack no longer sells finds nothing. */
    public SearchCompassResult execute(SearchCompassParams params) {
        if (params.place().isEmpty()) return without(Enums.SearchOutcome.NOTHING);
        PlaceEntity place = params.place().get();
        if (!params.search().spawnsHere(place.structures())) {
            return without(Enums.SearchOutcome.OTHER_DIMENSION);
        }
        Optional<FoundSpotEntity> found =
                params.search().nearest(place.structures(), params.radiusChunks());
        if (found.isEmpty()) return without(Enums.SearchOutcome.NOTHING);
        boolean same = params.owned().lastFound(place.id()).equals(found);
        params.owned().remember(place.id(), found.get());
        double dx = found.get().x() - params.search().x();
        double dz = found.get().z() - params.search().z();
        return new SearchCompassResult(
                same ? Enums.SearchOutcome.SAME_PLACE : Enums.SearchOutcome.NEW_PLACE,
                found,
                Math.round(Math.hypot(dx, dz)));
    }

    /** An outcome with nothing to point at. */
    private static SearchCompassResult without(Enums.SearchOutcome outcome) {
        return new SearchCompassResult(outcome, Optional.empty(), 0);
    }
}
