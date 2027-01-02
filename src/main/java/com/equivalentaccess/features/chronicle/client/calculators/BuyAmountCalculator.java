package com.equivalentaccess.features.chronicle.client.calculators;

import com.equivalentaccess.core.constants.Enums;

/** How many a press of Buy asks for, by the keys held, as items move in the game's own menus. */
public final class BuyAmountCalculator {
    /** Holds functions only: never made. */
    private BuyAmountCalculator() {}

    /** All with Control, a handful with Shift, else one. */
    public static Enums.BuyAmount of(boolean shift, boolean control) {
        if (control) return Enums.BuyAmount.ALL;
        return shift ? Enums.BuyAmount.BULK : Enums.BuyAmount.ONE;
    }
}
