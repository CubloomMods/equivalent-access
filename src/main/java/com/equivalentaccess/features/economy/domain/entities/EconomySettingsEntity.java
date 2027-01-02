package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.core.constants.Constants;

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

    /**
     * These settings as sigils are priced by them: at this percentage, but never below the mod's
     * own, so that summoning to sell earns no more than the margin and selling less does not make
     * sigils cheaper.
     */
    public EconomySettingsEntity forSigilPrices() {
        return new EconomySettingsEntity(
                Math.max(Constants.Value.DEFAULT_SELL_PERCENT, sellPercent), money);
    }

    /** Rejects a percentage that would take money for a sale or pay more than buying costs. */
    public EconomySettingsEntity {
        if (sellPercent < 0 || sellPercent > 100) {
            throw new IllegalArgumentException(
                    "sellPercent must be from 0 to 100, not " + sellPercent);
        }
    }
}
