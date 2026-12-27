package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.List;

/** The places a pack sells compasses for, how far a search reaches, and how the page looks. */
public record CompassCatalogEntity(
        List<PlaceEntity> places,
        int searchRings,
        int searchSeconds,
        CompassIconsEntity icons,
        CompassMetalsEntity metals) {
    /** Keeps its own copy of the places. */
    public CompassCatalogEntity {
        places = List.copyOf(places);
    }

    /** A catalog with no icons or shares of its own. */
    public CompassCatalogEntity(List<PlaceEntity> places, int searchRings, int searchSeconds) {
        this(
                places,
                searchRings,
                searchSeconds,
                CompassIconsEntity.NONE,
                CompassMetalsEntity.DEFAULT);
    }
}
