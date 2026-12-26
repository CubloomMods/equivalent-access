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
              "bulkAmount": 10,
              "mostPerPurchase": 1000,
              "listedInHover": 8,
              "holdings": []
            }
            """;

    /** The icon of a holding that names none. */
    public static final String DEFAULT_ICON = "minecraft:gold_ingot";

    /** No price or income goes past this, so that sums of them cannot wrap around. */
    public static final long MOST_COPPER = Long.MAX_VALUE / 4;

    /** How much more each further holding costs when the file does not say. */
    public static final double DEFAULT_COST_GROWTH = 1.15;

    /** Passive income is paid once a second. */
    public static final int TICKS_PER_PAYOUT = 20;

    /** How long a holding fills before it stops, unless the pack says otherwise. */
    public static final int DEFAULT_CAP_MINUTES = 120;

    /** How many the middle seal buys, unless the pack says otherwise. */
    public static final int DEFAULT_BULK = 10;

    /** The most one purchase buys, unless the pack says otherwise. */
    public static final int DEFAULT_MOST_PER_PURCHASE = 1_000;

    /** The most a pack may let one purchase buy, as every price is worked out. */
    public static final int LARGEST_PURCHASE = 10_000;

    /** The holdings named in the hover over "Collect all", unless the pack says otherwise. */
    public static final int DEFAULT_LISTED = 8;

    /** The most holdings that hover may name, so that it fits a screen. */
    public static final int LARGEST_LISTED = 20;

    /** Game ticks in a minute. */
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

    /** The sound of a seal coming down, in {@code sounds.json}. */
    public static final String STAMP_SOUND = "estate.stamp";

    /** The sound of collecting, in {@code sounds.json}. */
    public static final String COLLECT_SOUND = "coins";

    /** The sound of a holding filling up, in {@code sounds.json}. */
    public static final String FULL_SOUND = "estate.full";

    /** The fewest ticks between two answers to a client asking how its estate stands. */
    public static final int REQUEST_TICKS = 10;

    /** The fewest ticks between two purchases or collections answered for one player. */
    public static final int ACTION_TICKS = 4;

    /** The sound of signing a Holding Deed, in {@code sounds.json}. */
    public static final String DEED_SOUND = "estate.deed";

    /** The left edge of what the Estate writes on its paper, from the window's own. */
    public static final int PAGE_LEFT = 14;

    /** The right edge of it. */
    public static final int PAGE_RIGHT = 166;

    /** The middle of the window. */
    public static final int PAGE_MIDDLE = 90;

    private IncomeConstants() {}
}
