package com.equivalentaccess.features.surveyor.domain.calculators;

import com.equivalentaccess.features.surveyor.domain.entities.FoundSpotEntity;
import java.util.OptionalLong;

/** How far, over the ground, a player is from where a compass last found its place. */
public final class CompassDistanceCalculator {
    /** Holds functions only: never made. */
    private CompassDistanceCalculator() {}

    /** The blocks to the spot; empty from another dimension, where it means nothing. */
    public static OptionalLong of(FoundSpotEntity spot, String dimension, double x, double z) {
        if (!spot.dimension().equals(dimension)) return OptionalLong.empty();
        return OptionalLong.of(Math.round(Math.hypot(spot.x() - x, spot.z() - z)));
    }
}
