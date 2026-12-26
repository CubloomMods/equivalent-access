package com.equivalentaccess.features.surveyor.domain;

import com.equivalentaccess.core.constants.Constants;

/** Which way and how far a spot is. */
public record Bearing(String direction, int distance) {

    /** The bearing from a position to a spot; south is towards growing z. */
    public static Bearing from(double x, double z, StructureSpot spot) {
        double dx = spot.x() - x;
        double dz = spot.z() - z;
        int distance = (int) Math.round(Math.sqrt(dx * dx + dz * dz));
        int eighth = (int) Math.floorMod(Math.round(Math.toDegrees(Math.atan2(-dx, dz)) / 45.0), 8);
        return new Bearing(Constants.Locator.DIRECTIONS.get(eighth), distance);
    }
}
