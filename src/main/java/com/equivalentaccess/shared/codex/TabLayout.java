package com.equivalentaccess.shared.codex;

/**
 * How wide the Codex tabs are: as wide as they like, but never wider than the window allows. Pure
 * arithmetic, so it can be tested.
 */
public final class TabLayout {
    public static final int TAB_W = 82, ICON_ONLY_BELOW = 70;

    private TabLayout() {}

    /** The widest tab (at most TAB_W) that lets `tabs` tabs fit in `width`. */
    public static int tabWidthFor(int width, int tabs) {
        return Math.min(TAB_W, width / Math.max(1, tabs));
    }
}
