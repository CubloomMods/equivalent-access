package com.equivalentaccess.features.surveyor.domain;

import java.util.Optional;

/** Looks for structures around one player. */
public interface StructureSearch {
    /** True when the game has the structure, or the structure tag written "#ns:tag". */
    boolean knows(String target);

    /** The nearest one within the radius. */
    Optional<StructureSpot> nearest(String target, int radiusChunks);

    /** The searcher's position, east-west. */
    double x();

    /** The searcher's position, north-south. */
    double z();
}
