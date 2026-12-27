package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.List;

/** The places a pack sells compasses for, and how far a search reaches. */
public record CompassCatalogEntity(List<PlaceEntity> places, int searchRings, int searchSeconds) {
    /** Keeps its own copy of the places. */
    public CompassCatalogEntity {
        places = List.copyOf(places);
    }
}
