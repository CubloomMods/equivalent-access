package com.equivalentaccess.core.constants;

/** Sizes and names of the Codex window. */
public final class CodexConstants {
    /** Window width in pixels. */
    public static final int WIDTH = 180;

    /** Window height in pixels. */
    public static final int HEIGHT = 216;

    /** Height of the tab row in pixels. */
    public static final int TAB_HEIGHT = 20;

    /** The widest a tab gets, in pixels. */
    public static final int TAB_WIDTH = 82;

    /** A tab narrower than this shows only its icon. */
    public static final int ICON_ONLY_BELOW = 70;

    /** The tab id of the collection, the first page. */
    public static final String COLLECTION_TAB = "collection";

    /** Width of one cell of the catalog grid. */
    public static final int CELL = 18;

    /** Columns of the catalog grid. */
    public static final int GRID_COLUMNS = 9;

    /** Rows of the catalog grid that are shown at once. */
    public static final int GRID_ROWS = 5;

    /** Left edge of the grid inside the window. */
    public static final int GRID_X = 9;

    /** Top edge of the grid inside the window. */
    public static final int GRID_Y = 39;

    /** Names listed in the question before a sale; the rest are counted. */
    public static final int LISTED_CONTENTS = 5;

    /** Slots of the player's inventory in the menu; they come first. */
    public static final int INVENTORY_SLOTS = 36;

    /** The menu's sell slot. */
    public static final int SELL_SLOT = INVENTORY_SLOTS;

    /** Stands for the cursor where a slot index is expected. */
    public static final int CURSOR = -1;

    /** Left edge of the inventory inside the window. */
    public static final int INVENTORY_X = 10;

    /** Top edge of the inventory inside the window. */
    public static final int INVENTORY_Y = 133;

    /** Left edge of the sell slot. */
    public static final int SELL_X = 154;

    /** Top edge of the sell slot. */
    public static final int SELL_Y = 19;

    /** Top of the line that says why a trade failed, inside the window. */
    public static final int NOTICE_Y = 110;

    /** Client ticks that line stays. */
    public static final int NOTICE_TICKS = 80;

    /** Left edge of the scrollbar inside the window. */
    public static final int SCROLL_X = 173;

    /** Width of the scrollbar. */
    public static final int SCROLL_WIDTH = 4;

    /** The thumb of the scrollbar is never shorter than this. */
    public static final int SMALLEST_THUMB = 8;

    /** Client ticks a sale's amount shows: two seconds. */
    public static final int FLOAT_TICKS = 40;

    /** How loud the Codex plays when the player has not chosen, in percent. */
    public static final int DEFAULT_VOLUME = 60;

    /** Top of the search box inside the window. */
    public static final int SEARCH_Y = 20;

    /** Width of the search box. */
    public static final int SEARCH_WIDTH = 141;

    /** Height of the search box. */
    public static final int SEARCH_HEIGHT = 14;

    /** How often the server looks whether prices changed, in ticks. */
    public static final int VALUE_CHECK_TICKS = 20;

    /** The file that turns the ways into the Codex on and off. */
    public static final String ACCESS_FILE = "access.json";

    /** What a new pack finds in {@code access.json}: every way on. */
    public static final String SAMPLE_ACCESS =
            """
            {
                "table": true,
                "tablet": true,
                "key": true
            }
            """;

    /** Blocks past normal reach that a player may step from the table before the Codex closes. */
    public static final double TABLE_EXTRA_REACH = 4.0;

    /** Stands for "no inventory slot is held in place". */
    public static final int NO_KEPT_SLOT = -1;

    /** Holds constants only: never made. */
    /** The sound of turning a page or changing what a list shows, in {@code sounds.json}. */
    public static final String PAGE_SOUND = "page";

    /** The sound of marking, locking or answering, in {@code sounds.json}. */
    public static final String CLICK_SOUND = "click";

    /** The sound of a click that cannot be carried out, in {@code sounds.json}. */
    public static final String REFUSED_SOUND = "refused";

    private CodexConstants() {}
}
