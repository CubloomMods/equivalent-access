package com.equivalentaccess.features.economy.money.domain.calculators;

/** Sums of whole copper. Results too large for a long stay at {@link Long#MAX_VALUE}. */
public final class PricingCalculator {

    /** Holds functions only: never made. */
    private PricingCalculator() {}

    /** The price of {@code count} items at {@code unit} each; 0 when either is not positive. */
    public static long total(long unit, int count) {
        if (unit <= 0 || count <= 0) return 0;
        return unit > Long.MAX_VALUE / count ? Long.MAX_VALUE : unit * count;
    }

    /** The sum of two amounts that are not negative. */
    public static long sum(long first, long second) {
        long sum = first + second;
        return sum < 0 ? Long.MAX_VALUE : sum;
    }
}
