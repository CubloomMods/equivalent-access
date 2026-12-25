package com.equivalentaccess.core.constants;

/** Names, defaults and samples of the income feature. */
public final class IncomeConstants {
    /** The generators file a fresh install gets: no generators, so packs opt in. */
    public static final String GENERATORS_SAMPLE =
            """
            {
              "generators": []
            }
            """;

    /** The income file a fresh install gets: no base income. */
    public static final String INCOME_SAMPLE =
            """
            {
              "baseEmcPerMinute": 0,
              "intervalTicks": 20
            }
            """;

    /** The icon of a generator that names none. */
    public static final String DEFAULT_ICON = "minecraft:gold_ingot";

    /** How much more each further generator costs when the file does not say. */
    public static final double DEFAULT_COST_GROWTH = 1.15;

    /** Game ticks between payouts when the file does not say. */
    public static final int DEFAULT_INTERVAL_TICKS = 20;

    /** Game ticks in a minute. */
    public static final long TICKS_PER_MINUTE = 20L * 60L;

    private IncomeConstants() {}
}
