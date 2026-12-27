package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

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

    /** The same facts without the creatures and items the game does not have. */
    public PlaceFactsEntity keeping(Predicate<String> creature, Predicate<String> item) {
        return new PlaceFactsEntity(
                danger,
                residents.stream().filter(creature).toList(),
                loot.stream().filter(item).toList(),
                only.stream().filter(item).toList(),
                description);
    }
}
