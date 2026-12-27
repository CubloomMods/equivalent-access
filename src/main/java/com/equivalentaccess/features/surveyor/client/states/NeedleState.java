package com.equivalentaccess.features.surveyor.client.states;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.client.calculators.NeedleAngleCalculator;
import java.util.Random;

/**
 * One needle's swing. Resting, it overshoots its target a little and settles; searching, it spins
 * and wiggles at random moments.
 */
public final class NeedleState {
    /** When and how widely it wiggles. */
    private final Random random;

    /** Where the needle is, clockwise from up. */
    private float angle;

    /** Degrees it moves each tick. */
    private float speed;

    /** The last tick it was moved on. */
    private long moved = Long.MIN_VALUE;

    /** Whether it was searching at its last move. */
    private boolean searching;

    /** The angle without the wiggle, while searching. */
    private float course;

    /** Ticks of spinning left before the next wiggle. */
    private int spinLeft;

    /** Ticks of the wiggle left. */
    private int wiggleLeft;

    /** Length of the running wiggle. */
    private int wiggle;

    /** Width of the running wiggle. */
    private float sway;

    /** A needle resting at {@code start}, wiggling as {@code random} decides. */
    public NeedleState(float start, Random random) {
        this.angle = start;
        this.random = random;
    }

    /** Swings towards a target, once a tick, and says where the needle is. */
    public float toward(float target, long tick) {
        if (tick != moved) {
            moved = tick;
            searching = false;
            float away = NeedleAngleCalculator.wrap(target - angle + 180f) - 180f;
            speed = speed * Constants.Compass.NEEDLE_DAMPING + away * Constants.Compass.NEEDLE_PULL;
            angle = NeedleAngleCalculator.wrap(angle + speed);
        }
        return angle;
    }

    /** Spins, now and then stopping to wiggle. */
    public float search(long tick) {
        if (tick == moved) return angle;
        moved = tick;
        if (!searching) {
            searching = true;
            course = angle;
            wiggleLeft = 0;
            spinLeft = between(Constants.Compass.SPIN_LEAST, Constants.Compass.SPIN_MOST);
        }
        if (wiggleLeft > 0) {
            wiggleLeft--;
            float fading = sway * wiggleLeft / wiggle;
            angle =
                    NeedleAngleCalculator.wrap(
                            course + fading * (float) Math.sin(wiggleLeft * 2.0));
            if (wiggleLeft == 0) {
                spinLeft = between(Constants.Compass.SPIN_LEAST, Constants.Compass.SPIN_MOST);
            }
        } else {
            course = NeedleAngleCalculator.wrap(course + Constants.Compass.SPIN_DEGREES);
            angle = course;
            if (--spinLeft <= 0) {
                wiggle = between(Constants.Compass.WIGGLE_LEAST, Constants.Compass.WIGGLE_MOST);
                wiggleLeft = wiggle;
                sway =
                        Constants.Compass.SWAY_LEAST
                                + random.nextFloat()
                                        * (Constants.Compass.SWAY_MOST
                                                - Constants.Compass.SWAY_LEAST);
            }
        }
        speed = Constants.Compass.SPIN_DEGREES;
        return angle;
    }

    /** Flicks the needle, as when a search ends with nothing: it swings before it drops. */
    public void flick() {
        speed = Constants.Compass.DROP_KICK;
    }

    /** Whether the needle was searching when it last moved. */
    public boolean searching() {
        return searching;
    }

    /** A whole number between two bounds, both included. */
    private int between(int least, int most) {
        return least + random.nextInt(most - least + 1);
    }
}
