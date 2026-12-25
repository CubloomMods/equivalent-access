package com.equivalentaccess.core.constants;

/** The denominations of the one balance, which is kept in copper. */
public final class MoneyConstants {
    /** Copper in one silver. */
    public static final long COPPER_PER_SILVER = 100;

    /** Copper in one gold. */
    public static final long COPPER_PER_GOLD = 10_000;

    /** Decimal places that show a copper amount exactly in gold. */
    public static final int GOLD_DECIMALS = 4;

    private MoneyConstants() {}
}
