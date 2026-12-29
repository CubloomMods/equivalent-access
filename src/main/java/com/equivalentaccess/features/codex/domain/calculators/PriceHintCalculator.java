package com.equivalentaccess.features.codex.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.codex.domain.entities.PriceTagEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;

/**
 * Which prices a tooltip shows: one, the one that matters where the player is, and the rest only
 * while shift is held.
 */
public final class PriceHintCalculator {
    /** Holds functions only: never made. */
    private PriceHintCalculator() {}

    /**
     * For an item the player has: what selling all of it pays. With shift, also what one of a stack
     * pays, and what one costs when it can be bought.
     */
    public static List<PriceTagEntity> held(
            long stackSells, OptionalLong buy, long eachSells, int count, boolean shift) {
        List<PriceTagEntity> lines = new ArrayList<>();
        lines.add(new PriceTagEntity(Enums.PriceLine.SELLS_FOR, stackSells));
        if (shift) {
            buy.ifPresent(cost -> lines.add(new PriceTagEntity(Enums.PriceLine.BUY, cost)));
            if (count > 1) lines.add(new PriceTagEntity(Enums.PriceLine.EACH, eachSells));
        }
        return lines;
    }

    /** For a learned item in the collection: what one costs, and with shift what one pays. */
    public static List<PriceTagEntity> offered(long buy, long eachSells, boolean shift) {
        List<PriceTagEntity> lines = new ArrayList<>();
        lines.add(new PriceTagEntity(Enums.PriceLine.BUY, buy));
        if (shift) lines.add(new PriceTagEntity(Enums.PriceLine.EACH, eachSells));
        return lines;
    }
}
