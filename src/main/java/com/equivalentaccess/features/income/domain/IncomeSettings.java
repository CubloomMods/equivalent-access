package com.equivalentaccess.features.income.domain;

/**
 * The passive income every player gets.
 *
 * @param baseEmcPerMinute EMC per minute without any generator
 * @param intervalTicks game ticks between payouts, at least one
 */
public record IncomeSettings(long baseEmcPerMinute, int intervalTicks) {
    /** True when this server tick pays. */
    public boolean isDue(int serverTick) {
        return serverTick % intervalTicks == 0;
    }
}
