package com.equivalentaccess.features.estate.domain.calculators;

/** How far along a short animation is. */
public final class MotionCalculator {
    /** Only the static sum is used. */
    private MotionCalculator() {}

    /** The whole amount this far from one to the other, both of them at least 0. */
    public static long between(long from, long to, float progress) {
        if (progress >= 1) return to;
        return from + (long) ((to - from) * (double) Math.max(0, progress));
    }

    /** From 0 at {@code start} to 1 after {@code duration} ticks, and it stays there. */
    public static float progress(float start, float now, int duration) {
        if (duration <= 0) return 1;
        return Math.max(0, Math.min(1, (now - start) / duration));
    }
}
