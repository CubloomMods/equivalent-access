package com.equivalentaccess.features.chronicle.domain.entities;

import com.equivalentaccess.core.constants.Constants;

/**
 * The income one kind of story holds for its owner until it is collected.
 *
 * @param amountTicks what is stored, as money times the ticks of a minute, so no fraction is lost
 * @param settledAt the game time up to which it is counted
 * @param capMinutes the cap in force when it was counted; 0 for none
 */
public record StoredIncomeEntity(long amountTicks, long settledAt, int capMinutes) {
    /**
     * This at a later time. It fills up to {@code newCap} minutes of {@code perMinute} and never
     * shrinks. A cap removed since the last count still applies to the time up to {@code now}.
     */
    public StoredIncomeEntity grownTo(long now, long perMinute, int newCap) {
        long elapsed = Math.max(0, now - settledAt);
        int cap = newCap == 0 ? capMinutes : newCap;
        long room = times(times(perMinute, cap), Constants.Income.TICKS_PER_MINUTE);
        long gained = cap == 0 ? 0 : times(perMinute, elapsed);
        long filled = gained > room - amountTicks ? room : amountTicks + gained;
        return new StoredIncomeEntity(
                Math.max(amountTicks, filled), Math.max(now, settledAt), newCap);
    }

    /** The whole amount that can be collected. */
    public long amount() {
        return amountTicks / Constants.Income.TICKS_PER_MINUTE;
    }

    /** What is left after the whole amount is taken. */
    public StoredIncomeEntity collected() {
        return new StoredIncomeEntity(
                amountTicks % Constants.Income.TICKS_PER_MINUTE, settledAt, capMinutes);
    }

    /** A product of two numbers of at least 0 that stops at the largest one. */
    private static long times(long a, long b) {
        return b != 0 && a > Long.MAX_VALUE / b ? Long.MAX_VALUE : a * b;
    }
}
