package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.calculators.CompassDistanceCalculator;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import java.util.Optional;

/** Remembers what a search found and says whether it is news. */
public final class FinishSearchUseCase {
    /** The outcome, with the distance to a spot that was found. */
    public SearchCompassResult execute(FinishSearchParams params) {
        if (params.found().isEmpty()) {
            return new SearchCompassResult(Enums.SearchOutcome.NOTHING, Optional.empty(), 0);
        }
        FoundSpotEntity spot = params.found().get();
        // the player left while it searched: a distance from here would mean nothing
        if (!spot.dimension().equals(params.dimension())) {
            return new SearchCompassResult(
                    Enums.SearchOutcome.OTHER_DIMENSION, Optional.empty(), 0);
        }
        boolean same = params.owned().lastFound(params.place()).equals(params.found());
        params.owned().remember(params.place(), spot);
        return new SearchCompassResult(
                same ? Enums.SearchOutcome.SAME_PLACE : Enums.SearchOutcome.NEW_PLACE,
                params.found(),
                CompassDistanceCalculator.of(spot, params.dimension(), params.x(), params.z())
                        .orElse(0));
    }
}
