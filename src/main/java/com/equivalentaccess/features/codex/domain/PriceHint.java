package com.equivalentaccess.features.codex.domain;

import com.equivalentaccess.core.constants.Enums;
import java.util.ArrayList;
import java.util.List;

/**
 * Which prices a tooltip shows: one, the one that matters where the player is, and the rest only
 * while shift is held.
 */
public final class PriceHint {
    /** Holds functions only: never made. */
    private PriceHint() {}

    /**
     * For an item the player has: what selling all of it pays. With shift, also what one costs, and
     * what one of a stack pays.
     */
    public static List<PriceTag> held(
            long stackSells, long buy, long eachSells, int count, boolean shift) {
        List<PriceTag> lines = new ArrayList<>();
        lines.add(new PriceTag(Enums.PriceLine.SELLS_FOR, stackSells));
        if (shift) {
            lines.add(new PriceTag(Enums.PriceLine.BUY, buy));
            if (count > 1) lines.add(new PriceTag(Enums.PriceLine.EACH, eachSells));
        }
        return lines;
    }

    /** For a learned item in the collection: what one costs, and with shift what one pays. */
    public static List<PriceTag> offered(long buy, long eachSells, boolean shift) {
        List<PriceTag> lines = new ArrayList<>();
        lines.add(new PriceTag(Enums.PriceLine.BUY, buy));
        if (shift) lines.add(new PriceTag(Enums.PriceLine.EACH, eachSells));
        return lines;
    }
}
