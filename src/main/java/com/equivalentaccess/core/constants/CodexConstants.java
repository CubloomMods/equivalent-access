package com.equivalentaccess.core.constants;

/** Sizes and names of the Codex window. */
public final class CodexConstants {
    /** Window width in pixels. */
    public static final int WIDTH = 262;

    /** Window height in pixels. */
    public static final int HEIGHT = 226;

    /** Height of the tab row in pixels. */
    public static final int TAB_HEIGHT = 20;

    /** The widest a tab gets, in pixels. */
    public static final int TAB_WIDTH = 82;

    /** A tab narrower than this shows only its icon. */
    public static final int ICON_ONLY_BELOW = 70;

    /** The tab id of the transmutation slots. */
    public static final String TRANSMUTATION_TAB = "transmutation";

    /** How long after the key press the next transmutation screen is still the Codex. */
    public static final long REQUEST_LIFETIME_MILLIS = 5_000;

    /** Slots of the player's inventory in the menu; they come first. */
    public static final int INVENTORY_SLOTS = 36;

    /** The menu's sell slot. */
    public static final int SELL_SLOT = INVENTORY_SLOTS;

    /** Stands for the cursor where a slot index is expected. */
    public static final int CURSOR = -1;

    /** Left edge of the inventory inside the window. */
    public static final int INVENTORY_X = 10;

    /** Top edge of the inventory inside the window. */
    public static final int INVENTORY_Y = 140;

    /** Left edge of the sell slot. */
    public static final int SELL_X = 208;

    /** Top edge of the sell slot. */
    public static final int SELL_Y = 160;

    private CodexConstants() {}
}
