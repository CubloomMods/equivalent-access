package com.equivalentaccess.features.estate.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import com.equivalentaccess.features.estate.domain.services.IncomeRateService;

/**
 * Pays passive income once a second. The rate is per minute, so each payout adds rate times the
 * second to a carry and pays the whole copper in it, which loses nothing to rounding.
 */
public final class PayIncomeUseCase {
    /** What an estate earns. */
    private final IncomeRateService rate;

    /** Whose stores are stamped. */
    private final HoldingRepository holdings;

    /** What each holding holds. */
    private final HoldingStoresService stores;

    /** Pays at the rate of {@code rate}. */
    public PayIncomeUseCase(
            IncomeRateService rate, HoldingRepository holdings, HoldingStoresService stores) {
        this.rate = rate;
        this.holdings = holdings;
        this.stores = stores;
    }

    /** Pays a second's income on every twentieth tick. */
    public void execute(PayIncomeParams params) {
        if (params.serverTick() % Constants.Income.TICKS_PER_PAYOUT != 0) return;
        EstateRepository estate = params.estate();
        stamp(estate, params.now());
        // bounded, so that a huge rate from a pack cannot wrap around
        long perMinute =
                Math.min(
                        rate.directPerMinute(estate),
                        Constants.Income.MOST_COPPER / Constants.Income.TICKS_PER_PAYOUT);
        long carry = estate.carry() + perMinute * Constants.Income.TICKS_PER_PAYOUT;
        long pay = carry / Constants.Income.TICKS_PER_MINUTE;
        estate.setCarry(carry % Constants.Income.TICKS_PER_MINUTE);
        if (pay > 0 && params.wallet().add(pay)) estate.addEarned(pay);
    }

    /**
     * Starts the clock of a capped holding that has none, and keeps an uncapped one's current, so
     * that a cap set later does not pay that time again.
     */
    private void stamp(EstateRepository estate, long now) {
        for (HoldingEntity g : holdings.all()) {
            if (estate.owned(g.id()) == 0) continue;
            boolean counted = estate.stored(g.id()).isPresent();
            boolean capped = stores.capMinutes(g, estate.owned(g.id())) != 0;
            // an uncapped holding that was never stored needs no clock until a cap starts one
            if (capped ? !counted : counted) stores.settle(estate, g, now);
        }
    }
}
