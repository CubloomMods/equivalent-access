package com.equivalentaccess.features.codex.client.calculators;

/** How much of a bar is filled. */
public final class BarCalculator {
    /** Holds functions only: never made. */
    private BarCalculator() {}

    /**
     * The filled pixels of a bar {@code width} wide for {@code done} of {@code whole}: all of it
     * only when everything is done, and at least one once something is.
     */
    public static int filled(long done, long whole, int width) {
        if (whole <= 0 || done <= 0) return 0;
        if (done >= whole) return width;
        int filled = (int) (width * ((double) done / whole));
        return Math.max(1, Math.min(width - 1, filled));
    }
}
