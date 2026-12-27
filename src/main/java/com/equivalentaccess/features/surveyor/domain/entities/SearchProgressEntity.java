package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.Optional;

/** How far a search has got: still going, or ended with a spot or without one. */
public record SearchProgressEntity(boolean pending, Optional<FoundSpotEntity> spot) {
    /** A search that is still going. */
    public static final SearchProgressEntity PENDING =
            new SearchProgressEntity(true, Optional.empty());

    /** A search that ended with this. */
    public static SearchProgressEntity done(Optional<FoundSpotEntity> spot) {
        return new SearchProgressEntity(false, spot);
    }
}
