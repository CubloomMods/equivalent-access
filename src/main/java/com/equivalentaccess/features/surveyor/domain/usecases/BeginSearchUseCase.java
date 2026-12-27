package com.equivalentaccess.features.surveyor.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.surveyor.domain.entities.CommandFinderEntity;
import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.equivalentaccess.features.surveyor.domain.gateways.RunningSearchGateway;
import com.equivalentaccess.features.surveyor.domain.gateways.StructureSearchGateway;
import java.util.Optional;

/** Starts the search for a compass's place, when there is one to search for here. */
public final class BeginSearchUseCase {
    /** A running search; nothing for a place no longer sold or in the wrong dimension. */
    public BeginSearchResult execute(BeginSearchParams params) {
        if (params.place().isEmpty()) return ended(Enums.SearchOutcome.NOTHING);
        PlaceEntity place = params.place().get();
        if (!searchableHere(place, params.search())) {
            return ended(Enums.SearchOutcome.OTHER_DIMENSION);
        }
        RunningSearchGateway running =
                place.finder().isPresent()
                        ? params.search().ask(place.finder().get())
                        : params.search().nearest(place.structures(), params.rings());
        return new BeginSearchResult(Optional.of(running), Optional.empty());
    }

    /** Whether the player's dimension can hold the place. */
    private static boolean searchableHere(PlaceEntity place, StructureSearchGateway search) {
        return place.finder()
                .map((CommandFinderEntity finder) ->
                        finder.dimensions().isEmpty()
                                || finder.dimensions().contains(search.dimension()))
                .orElseGet(() -> search.spawnsHere(place.structures()));
    }

    /** No search, for this reason. */
    private static BeginSearchResult ended(Enums.SearchOutcome outcome) {
        return new BeginSearchResult(Optional.empty(), Optional.of(outcome));
    }
}
