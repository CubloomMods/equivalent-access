package com.equivalentaccess.shared.money;

import java.math.BigInteger;

/**
 * Turns item values into prices in whole copper. Every price rounds up, for one item, so that
 * buying many and selling them one by one never pays more than it cost while selling is no dearer
 * than buying (a pack may choose otherwise). Results too large for a long stay at {@link
 * Long#MAX_VALUE}.
 */
public final class Pricing {
    private static final BigInteger HUNDRED = BigInteger.valueOf(100);
    private static final BigInteger LARGEST = BigInteger.valueOf(Long.MAX_VALUE);

    private Pricing() {}

    /**
     * The price of one item worth {@code value} at {@code percent}; 0 when either is not positive.
     */
    public static long unit(long value, int percent) {
        return worn(value, percent, 1, 1);
    }

    /**
     * The price of one item with {@code remaining} of {@code max} durability left. An item with no
     * durability has {@code max} 0 and is priced whole.
     */
    public static long worn(long value, int percent, int remaining, int max) {
        if (value <= 0 || percent <= 0) return 0;
        int whole = Math.max(1, max);
        int left = max <= 0 ? whole : Math.max(0, Math.min(remaining, max));
        BigInteger[] parts =
                BigInteger.valueOf(value)
                        .multiply(BigInteger.valueOf(percent))
                        .multiply(BigInteger.valueOf(left))
                        .divideAndRemainder(HUNDRED.multiply(BigInteger.valueOf(whole)));
        BigInteger up = parts[1].signum() == 0 ? parts[0] : parts[0].add(BigInteger.ONE);
        return up.min(LARGEST).longValue();
    }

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
