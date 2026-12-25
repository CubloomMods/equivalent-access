package com.equivalentaccess.core.constants;

/** Fixed values of summoning. */
public final class SummonConstants {
    /** The summon file a fresh install gets: nothing can be summoned. */
    public static final String SAMPLE =
            """
            {
              "allowed": [],
              "noLoot": false,
              "lootCuts": []
            }
            """;

    /** Marks a summoned creature in its saved data, so the mark survives restarts. */
    public static final String SUMMONED_TAG = "equivalent_access_summoned";

    /** Sigils are bought and used in numbers, so a slot holds many. */
    public static final int MAX_STACK = 64;

    private SummonConstants() {}
}
