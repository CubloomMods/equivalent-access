package com.equivalentaccess.shared.codex;

import com.equivalentaccess.core.constants.CodexConstants;

/**
 * How wide the Codex tabs are: as wide as they like, but never wider than the window allows. Pure
 * arithmetic, so it can be tested.
 */
public final class TabLayout {
    /** Holds functions only: never made. */
    private TabLayout() {}

    /** The widest tab (at most CodexConstants.TAB_WIDTH) that lets `tabs` tabs fit in `width`. */
    public static int tabWidthFor(int width, int tabs) {
        return Math.min(CodexConstants.TAB_WIDTH, width / Math.max(1, tabs));
    }
}
