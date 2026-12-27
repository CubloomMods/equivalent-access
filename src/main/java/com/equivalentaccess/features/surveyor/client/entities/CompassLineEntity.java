package com.equivalentaccess.features.surveyor.client.entities;

import com.equivalentaccess.features.surveyor.domain.entities.CompassRowEntity;
import java.util.Optional;

/** One line of the list: a category's heading, or the sign of a place under it. */
public record CompassLineEntity(
        String category, int places, boolean folded, Optional<CompassRowEntity> row) {
    /** A heading over {@code places} places. */
    public static CompassLineEntity heading(String category, int places, boolean folded) {
        return new CompassLineEntity(category, places, folded, Optional.empty());
    }

    /** The sign of one place. */
    public static CompassLineEntity sign(CompassRowEntity row) {
        return new CompassLineEntity(row.category(), 1, false, Optional.of(row));
    }
}
