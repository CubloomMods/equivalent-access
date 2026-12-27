package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.List;
import java.util.Optional;

/** What a pack says of a place: what the page shows before its compass is bought. */
public record PlaceFactsEntity(
        Optional<Integer> danger,
        List<String> residents,
        List<String> loot,
        List<String> only,
        Optional<String> description) {
    /** A place nothing is said of. */
    public static final PlaceFactsEntity NONE =
            new PlaceFactsEntity(
                    Optional.empty(), List.of(), List.of(), List.of(), Optional.empty());

    /** Keeps its own copies of the lists. */
    public PlaceFactsEntity {
        residents = List.copyOf(residents);
        loot = List.copyOf(loot);
        only = List.copyOf(only);
    }
}
