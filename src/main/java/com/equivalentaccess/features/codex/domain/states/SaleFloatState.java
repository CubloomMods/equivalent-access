package com.equivalentaccess.features.codex.domain.states;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.money.domain.calculators.PricingCalculator;

/** The amount shown after a sale. Sales made while it still shows add up into one amount. */
public final class SaleFloatState {
    /** The copper shown, summed over sales in quick succession. */
    private long amount;

    /** Ticks before the amount fades. */
    private int ticksLeft;

    /** How many sales were counted, to play a sound for each. */
    private int sales;

    /** Shows a sale of this much; a sale that paid nothing is only counted. */
    public void add(long copper) {
        sales++;
        if (copper <= 0) return;
        amount = ticksLeft > 0 ? PricingCalculator.sum(amount, copper) : copper;
        ticksLeft = Constants.Codex.FLOAT_TICKS;
    }

    /** One client tick passed. */
    public void tick() {
        if (ticksLeft > 0) ticksLeft--;
    }

    /** True while there is something to draw. */
    public boolean showing() {
        return ticksLeft > 0;
    }

    /** The amount to draw. */
    public long amount() {
        return amount;
    }

    /** A number that grows with every sale, so that each can be heard once. */
    public int sales() {
        return sales;
    }

    /** Forgets the amount when the window closes. */
    public void clear() {
        ticksLeft = 0;
    }
}
