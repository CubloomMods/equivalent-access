package com.equivalentaccess.core.constants;

import java.util.List;

/** Names, defaults and samples of the income feature. */
public final class IncomeConstants {
    /** The estate file a fresh install gets: no base income and no holdings, so packs opt in. */
    public static final String ESTATE_SAMPLE =
            """
            {
              "baseIncome": 0,
              "capMinutes": 120,
              "holdings": []
            }
            """;

    /** The icon of a holding that names none. */
    public static final String DEFAULT_ICON = "minecraft:gold_ingot";

    /** How much more each further holding costs when the file does not say. */
    /** No price or income goes past this, so that sums of them cannot wrap around. */
    public static final long MOST_COPPER = Long.MAX_VALUE / 4;

    public static final double DEFAULT_COST_GROWTH = 1.15;

    /** Passive income is paid once a second. */
    public static final int TICKS_PER_PAYOUT = 20;

    /** Game ticks in a minute. */
    /** How long a holding fills before it stops, unless the pack says otherwise. */
    public static final int DEFAULT_CAP_MINUTES = 120;

    /** How many "ten" buys. */
    public static final int TEN = 10;

    /** The most one purchase buys, which also bounds buying free holdings. */
    public static final int MOST_PER_PURCHASE = 1_000;

    public static final long TICKS_PER_MINUTE = 20L * 60L;

    /** The tab id of the Estate. */
    public static final String ESTATE_TAB = "estate";

    /** Where the Estate tab goes in the tab row. */
    public static final int ESTATE_TAB_ORDER = 10;

    /** The height of one holding on the index. */
    public static final int ROW_HEIGHT = 20;

    /** Holding rows on one page. */
    public static final int ROWS_PER_PAGE = 6;

    /** Pixels from the top of the window to the first row. */
    public static final int FIRST_ROW_Y = 39;

    /** Holds constants only: never made. */
    /** How long a purchase or collection is waited for; a refused one is forgotten after it. */
    public static final int ANSWER_TICKS = 40;

    /** The longest wait still told in minutes. */
    public static final long LONGEST_IN_MINUTES = 90;

    /** The longest wait still told in hours. */
    public static final long LONGEST_IN_HOURS = 48;

    /** The scene of a holding that names none, or one no resource pack has. */
    public static final String DEFAULT_SCENE = "equivalent_access:workshop";

    /** The numbers owned at which a scene grows, for a holding without tiers. */
    public static final List<Integer> SCENE_STEPS = List.of(10, 25, 50);

    /** A scene picture's width. */
    public static final int SCENE_WIDTH = 152;

    /** A scene picture's height. */
    public static final int SCENE_HEIGHT = 52;

    /** Ticks a newly bought holding's scene takes to ink itself in. */
    public static final int REVEAL_TICKS = 24;

    /** Ticks a bought holding's seal takes to press down and scatter. */
    public static final int STAMP_TICKS = 14;

    /** The sound of a seal coming down, in {@code sounds.json}. */
    public static final String STAMP_SOUND = "estate.stamp";

    /** Ticks collected coins take to fly to the balance while it counts up. */
    public static final int BURST_TICKS = 24;

    /** The sound of collecting, in {@code sounds.json}. */
    public static final String COLLECT_SOUND = "coins";

    /** The most coins of one metal that fly. */
    public static final int BURST_COINS_OF_A_KIND = 5;

    /** The sound of a holding filling up, in {@code sounds.json}. */
    public static final String FULL_SOUND = "estate.full";

    /** The most holdings the hover over "Collect all" names. */
    public static final int MOST_SHARES = 8;

    /** The fewest ticks between two answers to a client asking how its estate stands. */
    public static final int REQUEST_TICKS = 10;

    private IncomeConstants() {}
}
