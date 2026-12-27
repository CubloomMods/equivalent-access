package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.List;
import java.util.Optional;

/**
 * A kind of place a compass is sold for. Several structures make one place, as the ruined portals
 * do.
 */
public record PlaceEntity(
        String id,
        List<String> structures,
        Optional<String> name,
        long price,
        Optional<String> category,
        String look,
        PlaceFactsEntity facts,
        Optional<CommandFinderEntity> finder) {
    /** Keeps its own copy of the structures. */
    public PlaceEntity {
        structures = List.copyOf(structures);
    }

    /** A place nothing is said of. */
    public PlaceEntity(
            String id,
            List<String> structures,
            Optional<String> name,
            long price,
            Optional<String> category,
            String look) {
        this(id, structures, name, price, category, look, PlaceFactsEntity.NONE);
    }

    /** A place of structures the mod searches for itself. */
    public PlaceEntity(
            String id,
            List<String> structures,
            Optional<String> name,
            long price,
            Optional<String> category,
            String look,
            PlaceFactsEntity facts) {
        this(id, structures, name, price, category, look, facts, Optional.empty());
    }
}
