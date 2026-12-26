package com.equivalentaccess.features.codex.shop.client.calculators;

import com.equivalentaccess.core.constants.Constants;

/**
 * How a row shares its width. A locked row needs only a padlock for a button, which leaves its
 * requirement the rest.
 */
public final class RowWidthsCalculator {
    /** The space a row's icon takes. */
    private static final int ICON = 20;

    /** The space between parts of a row. */
    private static final int GAP = 3;

    /** Holds functions only: never made. */
    private RowWidthsCalculator() {}

    /** The width of the row's button. */
    public static int button(boolean locked) {
        return locked ? Constants.Shop.LOCKED_BUTTON_WIDTH : Constants.Shop.BUTTON_WIDTH;
    }

    /** The room for the name and the line under it, in a window this wide. */
    public static int text(int window, boolean locked) {
        return window - 2 * Constants.Shop.MARGIN - ICON - button(locked) - GAP;
    }
}
