package com.equivalentaccess.core.constants;

/** Defaults of shop files. */
public final class ShopConstants {
    /** The icon of a shop or category that names none. */
    public static final String DEFAULT_ICON = "minecraft:book";

    /** Where a shop's tab goes when its file does not say. */
    public static final int DEFAULT_ORDER = 30;

    /** A rounding remainder this small does not cost a whole extra copper. */
    public static final double PRICE_NOISE = 1e-9;

    /** Height of one entry row, in pixels. */
    public static final int ROW_HEIGHT = 28;

    /** Entry rows on one page. */
    public static final int ROWS_PER_PAGE = 6;

    /** Pixels from the top of the window to the first row. */
    public static final int TOP_Y = 26;

    /** Left edge of the category list. */
    public static final int CATEGORY_X = 10;

    /** Width of the category list. */
    public static final int CATEGORY_WIDTH = 64;

    /** Height of one category. */
    public static final int CATEGORY_HEIGHT = 15;

    /** Left edge of the entries. */
    public static final int ENTRY_X = 80;

    /** How many stack texts stay parsed; far more than a pack's shops hold. */
    public static final int PARSED_STACKS = 4_096;

    private ShopConstants() {}
}
