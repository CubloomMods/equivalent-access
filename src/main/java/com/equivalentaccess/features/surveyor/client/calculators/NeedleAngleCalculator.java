package com.equivalentaccess.features.surveyor.client.calculators;

/** Works out where a needle points, in degrees clockwise from up. */
public final class NeedleAngleCalculator {
    /** No instances: only static members. */
    private NeedleAngleCalculator() {}

    /** The direction of a spot, seen by someone at a place looking along {@code yaw}. */
    public static float toward(double x, double z, float yaw, int spotX, int spotZ) {
        double heading = Math.toDegrees(Math.atan2(-(spotX + 0.5 - x), spotZ + 0.5 - z));
        return wrap((float) (heading - yaw));
    }

    /** The same angle within a full turn from 0. */
    public static float wrap(float degrees) {
        float turned = degrees % 360f;
        float positive = turned < 0 ? turned + 360f : turned;
        // a tiny negative turn rounds up to a full one
        return positive >= 360f ? 0f : positive;
    }
}
