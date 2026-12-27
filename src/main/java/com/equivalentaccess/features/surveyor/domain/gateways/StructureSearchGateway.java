package com.equivalentaccess.features.surveyor.domain.gateways;

import com.equivalentaccess.features.surveyor.domain.entities.StructureSpotEntity;
import java.util.Optional;

/** Looks for structures around one player. */
public interface StructureSearchGateway {
    /** True when the game has the structure, or the structure tag written "#ns:tag". */
    boolean knows(String target);

    /** The nearest one within the radius. */
    Optional<StructureSpotEntity> nearest(String target, int radiusChunks);

    /** The searcher's position, east-west. */
    double x();

    /** The searcher's position, north-south. */
    double z();
}
