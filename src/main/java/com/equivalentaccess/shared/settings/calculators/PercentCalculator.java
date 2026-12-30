package com.equivalentaccess.shared.settings.calculators;

/** A percentage of an amount, for the world's settings that scale the pack's numbers. */
public final class PercentCalculator {
    /** Holds functions only: never made. */
    private PercentCalculator() {}

    /** The percentage of an amount that is not negative, rounded down and never overflowing. */
    public static long of(long amount, int percent) {
        long hundreds = amount / 100;
        if (percent > 0 && hundreds > Long.MAX_VALUE / percent) return Long.MAX_VALUE;
        long whole = hundreds * percent;
        long rest = amount % 100 * percent / 100;
        return whole > Long.MAX_VALUE - rest ? Long.MAX_VALUE : whole + rest;
    }
}
