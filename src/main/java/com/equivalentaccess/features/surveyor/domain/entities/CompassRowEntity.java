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
        boolean favourite) {
    /** Keeps its own copy of the dimensions. */
    public CompassRowEntity {
        dimensions = List.copyOf(dimensions);
    }
}
