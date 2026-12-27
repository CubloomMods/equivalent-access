package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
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
        boolean same = params.owned().lastFound(params.place()).equals(params.found());
        params.owned().remember(params.place(), spot);
        return new SearchCompassResult(
                same ? Enums.SearchOutcome.SAME_PLACE : Enums.SearchOutcome.NEW_PLACE,
                params.found(),
                Math.round(Math.hypot(spot.x() - params.x(), spot.z() - params.z())));
    }
}
