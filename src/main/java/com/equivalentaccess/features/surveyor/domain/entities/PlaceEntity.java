package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.List;
import java.util.Optional;

/**
 * A kind of place a compass is sold for. Several structures make one place, as the ruined portals
 * do. Set dimensions limit where it is listed and searched; none leaves that to the game.
 */
public record PlaceEntity(
        String id,
        List<String> structures,
        Optional<String> name,
        long price,
        Optional<String> category,
        String look,
        PlaceFactsEntity facts,
        Optional<CommandFinderEntity> finder,
        List<String> dimensions) {
    /** Keeps its own copies of the lists. */
    public PlaceEntity {
        structures = List.copyOf(structures);
        dimensions = List.copyOf(dimensions);
    }

    /** A place whose dimensions the pack leaves to the game. */
    public PlaceEntity(
            String id,
            List<String> structures,
            Optional<String> name,
            long price,
            Optional<String> category,
            String look,
            PlaceFactsEntity facts,
            Optional<CommandFinderEntity> finder) {
        this(id, structures, name, price, category, look, facts, finder, List.of());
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
