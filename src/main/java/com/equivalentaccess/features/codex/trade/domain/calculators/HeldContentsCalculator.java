package com.equivalentaccess.features.codex.trade.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import java.util.Optional;

/**
 * Judges from what a modded item shows whether it keeps something a sale would lose. It names no
 * mod: an item is only asked what any item can be asked.
 */
public final class HeldContentsCalculator {
    /** Holds functions only: never made. */
    private HeldContentsCalculator() {}

    /**
     * The answer for one item.
     *
     * @param namesAnItem its data holds another item, such as an installed upgrade
     * @param reportsItems whether it has items inside, or empty when it cannot say
     * @param carriesAnId its data holds an identifier, which may point at contents kept elsewhere
     */
    public static Enums.Holding judge(
            boolean namesAnItem, Optional<Boolean> reportsItems, boolean carriesAnId) {
        if (namesAnItem) return Enums.Holding.HOLDS;
        if (reportsItems.orElse(false)) return Enums.Holding.HOLDS;
        // an empty answer may cover only a part of what the id points at
        return carriesAnId ? Enums.Holding.UNKNOWN : Enums.Holding.EMPTY;
    }
}
