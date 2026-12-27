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
        String look) {
    /** Keeps its own copy of the structures. */
    public PlaceEntity {
        structures = List.copyOf(structures);
    }
}
