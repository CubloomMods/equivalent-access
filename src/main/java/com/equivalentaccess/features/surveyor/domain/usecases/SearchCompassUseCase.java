package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.calculators.CommandAnswerCalculator;
import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import java.util.Optional;

/** Searches for the place of a compass and remembers what it found. */
public final class SearchCompassUseCase {
    /** The outcome of the search; a place the pack no longer sells finds nothing. */
    public SearchCompassResult execute(SearchCompassParams params) {
        if (params.place().isEmpty()) return without(Enums.SearchOutcome.NOTHING);
        PlaceEntity place = params.place().get();
        if (!searchableHere(place, params.search())) {
            return without(Enums.SearchOutcome.OTHER_DIMENSION);
        }
        Optional<FoundSpotEntity> found = find(place, params);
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

    /** Whether the player's dimension can hold the place. */
    private static boolean searchableHere(PlaceEntity place, StructureSearchGateway search) {
        return place.finder()
                .map(finder ->
                        finder.dimensions().isEmpty()
                                || finder.dimensions().contains(search.dimension()))
                .orElseGet(() -> search.spawnsHere(place.structures()));
    }

    /** The nearest spot, by the place's command when it has one. */
    private static Optional<FoundSpotEntity> find(PlaceEntity place, SearchCompassParams params) {
        if (place.finder().isPresent()) {
            return CommandAnswerCalculator.spot(
                    params.search().ask(place.finder().get()), params.search().dimension());
        }
        return params.search().nearest(place.structures(), params.radiusChunks());
    }

    /** An outcome with nothing to point at. */
    private static SearchCompassResult without(Enums.SearchOutcome outcome) {
        return new SearchCompassResult(outcome, Optional.empty(), 0);
    }
}
