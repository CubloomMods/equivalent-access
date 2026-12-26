package com.equivalentaccess.features.income.domain;

/** How far along a short animation is. */
public final class Motion {
    /** Only the static sum is used. */
    private Motion() {}

    /** From 0 at {@code start} to 1 after {@code duration} ticks, and it stays there. */
    public static float progress(long start, float now, int duration) {
        if (duration <= 0) return 1;
        return Math.max(0, Math.min(1, (now - start) / duration));
    }
}
