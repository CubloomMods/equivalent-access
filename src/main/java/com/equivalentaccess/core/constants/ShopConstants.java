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
    public static final int ROW_HEIGHT = 26;

    /** Entry rows on one page. */
    public static final int ROWS_PER_PAGE = 6;

    /** Pixels from the top of the window to the row of categories. */
    public static final int CATEGORY_Y = 18;

    /** Height of the row of categories. */
    public static final int CATEGORY_HEIGHT = 14;

    /** Pixels from the top of the window to the first entry. */
    public static final int TOP_Y = 35;

    /** Space left and right of the content. */
    public static final int MARGIN = 9;

    /** Width of a row's buy button. */
    public static final int BUTTON_WIDTH = 64;

    /** Width of the padlock button of a locked row. */
    public static final int LOCKED_BUTTON_WIDTH = 20;

    /** How many stack texts stay parsed; far more than a pack's shops hold. */
    public static final int PARSED_STACKS = 4_096;

    /** Holds constants only: never made. */
    private ShopConstants() {}
}
