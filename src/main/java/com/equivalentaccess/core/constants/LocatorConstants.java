package com.equivalentaccess.core.constants;

/** Fixed values of the structure locator. */
public final class LocatorConstants {
    /** The locator file a fresh install gets: searching is free. */
    public static final String SAMPLE =
            """
            {
              "emcCost": 0,
              "searchRadiusChunks": 100
            }
            """;

    /** How far a search reaches when the file does not say, in chunks. */
    public static final int DEFAULT_RADIUS_CHUNKS = 100;

    /** Ticks the compass rests after a search. */
    public static final int COOLDOWN_TICKS = 40;

    private LocatorConstants() {}
}
