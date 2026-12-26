package com.equivalentaccess.core.constants;

/** The files that price items, and what a missing one is given. */
public final class ValueConstants {
    /** The file of item values. */
    public static final String VALUES_FILE = "values.json";

    /** The file of the economy settings. */
    public static final String ECONOMY_FILE = "economy.json";

    /** What buying costs, as a percentage of the value, when the pack says nothing. */
    public static final int DEFAULT_BUY_PERCENT = 100;

    /** What selling pays, as a percentage of the value, when the pack says nothing. */
    public static final int DEFAULT_SELL_PERCENT = 75;

    /** The highest percentage a pack may set. */
    public static final int LARGEST_PERCENT = 10_000;

    /** The economy settings a pack starts from. */
    public static final String SAMPLE_ECONOMY =
            """
            {
                "buyPercent": 100,
                "sellPercent": 75
            }
            """;

    /** The values the mod ships with, inside its jar. */
    public static final String DEFAULT_VALUES = "/equivalent_access/default_values.json";

    /** What a new pack finds in {@code values.json}: no changes. */
    public static final String SAMPLE_VALUES =
            """
            {
                "values": {}
            }
            """;

    /** Holds constants only: never made. */
    private ValueConstants() {}
}
