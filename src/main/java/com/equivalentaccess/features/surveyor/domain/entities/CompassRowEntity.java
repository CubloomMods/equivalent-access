package com.equivalentaccess.features.surveyor.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import java.util.Optional;

/** What one player's page shows of one place. */
public record CompassRowEntity(
        String id,
        Optional<String> name,
        long price,
        String category,
        String mod,
        List<String> dimensions,
        Enums.CompassStanding standing,
        boolean favourite,
        String look,
        PlaceFactsEntity facts,
        List<String> toLearn) {
    /** Keeps its own copies of the lists. */
    public CompassRowEntity {
        dimensions = List.copyOf(dimensions);
        toLearn = List.copyOf(toLearn);
    }

    /** A row of a place nothing is said of. */
    public CompassRowEntity(
            String id,
            Optional<String> name,
            long price,
            String category,
            String mod,
            List<String> dimensions,
            Enums.CompassStanding standing,
            boolean favourite) {
        this(
                id,
                name,
                price,
                category,
                mod,
                dimensions,
                standing,
                favourite,
                id,
                PlaceFactsEntity.NONE,
                List.of());
    }
}
