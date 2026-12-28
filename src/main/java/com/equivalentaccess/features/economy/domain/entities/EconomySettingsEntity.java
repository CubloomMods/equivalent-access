package com.equivalentaccess.features.economy.domain.entities;

/**
 * What the economy takes for a purchase and gives for a sale, as percentages of an item's value. A
 * pack may set any pair; selling above buying lets players earn by trading back and forth.
 *
 * @param buyPercent at least 1
 * @param sellPercent at least 0
 * @param money the coins amounts are written in
 */
public record EconomySettingsEntity(int buyPercent, int sellPercent, MoneyEntity money) {
    /** Percentages with the mod's own coins. */
    public EconomySettingsEntity(int buyPercent, int sellPercent) {
        this(buyPercent, sellPercent, MoneyEntity.DEFAULT);
    }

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
