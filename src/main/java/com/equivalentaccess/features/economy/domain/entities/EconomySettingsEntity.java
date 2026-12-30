package com.equivalentaccess.features.economy.domain.entities;

/**
 * What a sale gives, as a percentage of the buy price, which is the item's value. A sale never pays
 * more than buying costs, so that trading back and forth earns nothing.
 *
 * @param sellPercent from 0 to 100
 * @param money the coins amounts are written in
 */
public record EconomySettingsEntity(int sellPercent, MoneyEntity money) {
    /** The percentage with the mod's own coins. */
    public EconomySettingsEntity(int sellPercent) {
        this(sellPercent, MoneyEntity.DEFAULT);
    }

    /** Rejects a percentage that would take money for a sale or pay more than buying costs. */
    public EconomySettingsEntity {
        if (sellPercent < 0 || sellPercent > 100) {
            throw new IllegalArgumentException(
                    "sellPercent must be from 0 to 100, not " + sellPercent);
        }
    }
}
