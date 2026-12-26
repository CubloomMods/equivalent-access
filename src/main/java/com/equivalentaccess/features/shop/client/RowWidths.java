package com.equivalentaccess.features.shop.client;

import com.equivalentaccess.core.constants.ShopConstants;

/**
 * How a row shares its width. A locked row needs only a padlock for a button, which leaves its
 * requirement the rest.
 */
final class RowWidths {
    /** The space a row's icon takes. */
    private static final int ICON = 20;

    /** The space between parts of a row. */
    private static final int GAP = 3;

    /** Holds functions only: never made. */
    private RowWidths() {}

    /** The width of the row's button. */
    static int button(boolean locked) {
        return locked ? ShopConstants.LOCKED_BUTTON_WIDTH : ShopConstants.BUTTON_WIDTH;
    }

    /** The room for the name and the line under it, in a window this wide. */
    static int text(int window, boolean locked) {
        return window - 2 * ShopConstants.MARGIN - ICON - button(locked) - GAP;
    }
}
