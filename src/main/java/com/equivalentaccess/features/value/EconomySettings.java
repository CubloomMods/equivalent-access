package com.equivalentaccess.features.value;

/**
 * What the economy takes for a purchase and gives for a sale, as percentages of an item's value.
 * Selling never pays a higher percentage than buying costs, so trading back and forth earns
 * nothing.
 *
 * @param buyPercent at least 1
 * @param sellPercent from 0 to {@code buyPercent}
 */
public record EconomySettings(int buyPercent, int sellPercent) {
    /** Rejects a pair of percentages that would make money from nothing or give items away. */
    public EconomySettings {
        if (buyPercent < 1 || sellPercent < 0 || sellPercent > buyPercent) {
            throw new IllegalArgumentException(
                    "buyPercent must be at least 1 and sellPercent from 0 to buyPercent, not "
                            + buyPercent
                            + " and "
                            + sellPercent);
        }
    }
}
