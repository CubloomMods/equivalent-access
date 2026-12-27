package com.equivalentaccess.features.estate.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.services.HoldingStoresService;
import com.equivalentaccess.features.estate.domain.services.IncomeRateService;
import java.util.Optional;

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
        stamp(params);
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
     * Starts the clock of a capped holding that has none and records a changed cap. A holding that
     * lost its cap has what it stored paid to the wallet, which is retried while that is refused.
     */
    private void stamp(PayIncomeParams params) {
        EstateRepository estate = params.estate();
        for (HoldingEntity g : holdings.all()) {
            if (estate.owned(g.id()) == 0) continue;
            Optional<StoredIncomeEntity> stored = estate.stored(g.id());
            int cap = stores.capMinutes(g, estate.owned(g.id()));
            if (cap != 0) {
                if (stored.map(StoredIncomeEntity::capMinutes).orElse(0) != cap) {
                    stores.settle(estate, g, params.now());
                }
                continue;
            }
            // an uncapped holding that was never stored needs no clock until a cap starts one
            if (stored.isEmpty()) continue;
            // kept current, so that a cap set later does not pay this time again
            StoredIncomeEntity counted = stores.at(estate, g, params.now());
            if (counted.copper() > 0 && params.wallet().add(counted.copper())) {
                estate.addEarned(counted.copper());
                counted = counted.collected();
            }
            // a fraction of a copper would never grow again here, so the carry pays it
            if (counted.copper() == 0) {
                estate.setCarry(estate.carry() + counted.copperTicks());
                counted = new StoredIncomeEntity(0, counted.settledAt(), 0);
            }
            estate.store(g.id(), counted);
        }
    }
}
