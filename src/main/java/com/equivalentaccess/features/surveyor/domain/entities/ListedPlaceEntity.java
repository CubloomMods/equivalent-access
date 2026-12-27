package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.List;

/** A place as the page lists it: under which mod, dimensions and category. */
public record ListedPlaceEntity(
        PlaceEntity place, String mod, List<String> dimensions, String category) {
    /** Keeps its own copy of the dimensions. */
    public ListedPlaceEntity {
        dimensions = List.copyOf(dimensions);
    }
}
