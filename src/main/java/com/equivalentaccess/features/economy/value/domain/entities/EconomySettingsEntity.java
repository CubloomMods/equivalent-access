package com.equivalentaccess.features.economy.value.domain.entities;

/**
 * What the economy takes for a purchase and gives for a sale, as percentages of an item's value. A
 * pack may set any pair; selling above buying lets players earn by trading back and forth.
 *
 * @param buyPercent at least 1
 * @param sellPercent at least 0
 */
public record EconomySettingsEntity(int buyPercent, int sellPercent) {
    /** Rejects percentages that would give items away or take money for a sale. */
    public EconomySettingsEntity {
        if (buyPercent < 1 || sellPercent < 0) {
            throw new IllegalArgumentException(
                    "buyPercent must be at least 1 and sellPercent at least 0, not "
                            + buyPercent
                            + " and "
                            + sellPercent);
        }
    }

    /** True when buying and reselling earns money. */
    public boolean sellsAboveBuying() {
        return sellPercent > buyPercent;
    }
}
