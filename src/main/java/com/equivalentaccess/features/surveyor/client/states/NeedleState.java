package com.equivalentaccess.features.surveyor.client.states;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.calculators.NeedleAngleCalculator;

/** One needle's swing: it overshoots its target a little and settles. */
public final class NeedleState {
    /** Where the needle is, clockwise from up. */
    private float angle;

    /** Degrees it moves each tick. */
    private float speed;

    /** The last tick it was moved on. */
    private long moved = Long.MIN_VALUE;

    /** A needle resting at {@code start}. */
    public NeedleState(float start) {
        this.angle = start;
    }

    /** Swings towards a target, once a tick, and says where the needle is. */
    public float toward(float target, long tick) {
        if (tick != moved) {
            moved = tick;
            float away = NeedleAngleCalculator.wrap(target - angle + 180f) - 180f;
            speed = speed * Constants.Compass.NEEDLE_DAMPING + away * Constants.Compass.NEEDLE_PULL;
            angle = NeedleAngleCalculator.wrap(angle + speed);
        }
        return angle;
    }

    /** Turns it freely, keeping that speed for when a target returns. */
    public float spin(long tick) {
        if (tick != moved) {
            moved = tick;
            speed = Constants.Compass.SPIN_DEGREES;
            angle = NeedleAngleCalculator.wrap(angle + speed);
        }
        return angle;
    }
}
