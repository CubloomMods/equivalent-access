package com.equivalentaccess.features.income.domain;

/**
 * The passive income every player gets.
 *
 * @param baseCoinsPerMinute Copper per minute without any generator
 * @param intervalTicks game ticks between payouts, at least one
 * @param capMinutes minutes of income a generator holds until collected; 0 pays it straight out
 */
public record IncomeSettings(long baseCoinsPerMinute, int intervalTicks, int capMinutes) {
    /** True when this server tick pays. */
    public boolean isDue(int serverTick) {
        return serverTick % intervalTicks == 0;
    }
}
