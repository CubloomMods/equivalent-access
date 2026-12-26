package com.equivalentaccess.features.income.domain;

import com.equivalentaccess.core.constants.IncomeConstants;

/**
 * The income one kind of generator holds for its owner until it is collected.
 *
 * @param copperTicks what is stored, in copper times the ticks of a minute, so no fraction is lost
 * @param settledAt the game time up to which it is counted
 */
public record StoredIncome(long copperTicks, long settledAt) {
    /**
     * This at a later time. It fills up to {@code capMinutes} of {@code perMinute} and never
     * shrinks; with no cap nothing is stored, as that income is paid straight out.
     */
    public StoredIncome grownTo(long now, long perMinute, int capMinutes) {
        long elapsed = Math.max(0, now - settledAt);
        long room = times(times(perMinute, capMinutes), IncomeConstants.TICKS_PER_MINUTE);
        long gained = capMinutes == 0 ? 0 : times(perMinute, elapsed);
        long filled = gained > room - copperTicks ? room : copperTicks + gained;
        return new StoredIncome(Math.max(copperTicks, filled), Math.max(now, settledAt));
    }

    /** The whole copper that can be collected. */
    public long copper() {
        return copperTicks / IncomeConstants.TICKS_PER_MINUTE;
    }

    /** What is left after the whole copper is taken. */
    public StoredIncome collected() {
        return new StoredIncome(copperTicks % IncomeConstants.TICKS_PER_MINUTE, settledAt);
    }

    /** A product of two numbers of at least 0 that stops at the largest one. */
    private static long times(long a, long b) {
        return b != 0 && a > Long.MAX_VALUE / b ? Long.MAX_VALUE : a * b;
    }
}
