package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.Holding;
import com.equivalentaccess.features.income.domain.HoldingRepository;
import com.equivalentaccess.features.income.domain.HoldingStores;
import com.equivalentaccess.features.income.domain.IncomeRate;

/**
 * Pays passive income once a second. The rate is per minute, so each payout adds rate times the
 * second to a carry and pays the whole copper in it, which loses nothing to rounding.
 */
public final class PayIncomeUseCase {
    /** What an estate earns. */
    private final IncomeRate rate;

    /** Whose stores are stamped. */
    private final HoldingRepository holdings;

    /** What each holding holds. */
    private final HoldingStores stores;

    /** Pays at the rate of {@code rate}. */
    public PayIncomeUseCase(IncomeRate rate, HoldingRepository holdings, HoldingStores stores) {
        this.rate = rate;
        this.holdings = holdings;
        this.stores = stores;
    }

    /** Pays a second's income on every twentieth tick. */
    public void execute(PayIncomeParams params) {
        if (params.serverTick() % IncomeConstants.TICKS_PER_PAYOUT != 0) return;
        Estate estate = params.estate();
        stamp(estate, params.now());
        // bounded, so that a huge rate from a pack cannot wrap around
        long perMinute =
                Math.min(
                        rate.directPerMinute(estate),
                        IncomeConstants.MOST_COPPER / IncomeConstants.TICKS_PER_PAYOUT);
        long carry = estate.carry() + perMinute * IncomeConstants.TICKS_PER_PAYOUT;
        long pay = carry / IncomeConstants.TICKS_PER_MINUTE;
        estate.setCarry(carry % IncomeConstants.TICKS_PER_MINUTE);
        if (pay > 0 && params.wallet().add(pay)) estate.addEarned(pay);
    }

    /**
     * Starts the clock of a capped holding that has none, and keeps an uncapped one's current, so
     * that a cap set later does not pay that time again.
     */
    private void stamp(Estate estate, long now) {
        for (Holding g : holdings.all()) {
            if (estate.owned(g.id()) == 0) continue;
            boolean counted = estate.stored(g.id()).isPresent();
            boolean capped = stores.capMinutes(g, estate.owned(g.id())) != 0;
            // an uncapped holding that was never stored needs no clock until a cap starts one
            if (capped ? !counted : counted) stores.settle(estate, g, now);
        }
    }
}
