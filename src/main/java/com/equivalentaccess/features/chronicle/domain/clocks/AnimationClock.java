package com.equivalentaccess.features.chronicle.domain.clocks;

import java.util.function.LongSupplier;

/**
 * Time in ticks for animations, which keeps running while the window is closed, so that one started
 * earlier is over when the window opens again.
 */
public final class AnimationClock {
    /** Real time in milliseconds. */
    private final LongSupplier millis;

    /** When the clock was made. */
    private final long start;

    /** Counts from now on {@code millis}. */
    public AnimationClock(LongSupplier millis) {
        this.millis = millis;
        this.start = millis.getAsLong();
    }

    /** Ticks since the clock was made, with the part of a tick. */
    public float ticks() {
        return (millis.getAsLong() - start) / 50f;
    }
}
