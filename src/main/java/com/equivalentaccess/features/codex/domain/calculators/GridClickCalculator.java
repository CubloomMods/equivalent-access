package com.equivalentaccess.features.codex.domain.calculators;

import com.equivalentaccess.core.constants.Enums;

/** What a click on the grid does while the mouse holds something. */
public final class GridClickCalculator {
    /** Holds functions only: never made. */
    private GridClickCalculator() {}

    /**
     * What came from the inventory sells. What was just bought never does: on its own cell one more
     * is bought, and anywhere else nothing happens.
     */
    public static Enums.GridClick of(boolean bought, boolean onItsOwnCell) {
        if (!bought) return Enums.GridClick.SELL;
        return onItsOwnCell ? Enums.GridClick.BUY : Enums.GridClick.NOTHING;
    }
}
