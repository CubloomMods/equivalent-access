package com.equivalentaccess.features.codex.domain.calculators;

import com.equivalentaccess.core.constants.Constants;

/**
 * How wide the Codex tabs are: as wide as they like, but never wider than the window allows. Pure
 * arithmetic, so it can be tested.
 */
public final class TabLayoutCalculator {
    /** Holds functions only: never made. */
    private TabLayoutCalculator() {}

    /** The widest tab (at most Constants.Codex.TAB_WIDTH) that lets `tabs` tabs fit in `width`. */
    public static int tabWidthFor(int width, int tabs) {
        return Math.min(Constants.Codex.TAB_WIDTH, width / Math.max(1, tabs));
    }
}
