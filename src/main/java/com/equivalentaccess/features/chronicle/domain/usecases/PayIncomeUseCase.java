package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.IncomeRateService;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import java.util.Optional;

/**
 * Pays passive income once a second. The rate is per minute, so each payout adds rate times the
 * second to a carry and pays the whole amount in it, which loses nothing to rounding.
 */
public final class PayIncomeUseCase {
    /** What a chronicle earns. */
    private final IncomeRateService rate;

    /** Whose stores are stamped. */
    private final StoryRepository stories;

    /** What each story holds. */
    private final StoryStoresService stores;

    /** Pays at the rate of {@code rate}. */
    public PayIncomeUseCase(
            IncomeRateService rate, StoryRepository stories, StoryStoresService stores) {
        this.rate = rate;
        this.stories = stories;
        this.stores = stores;
    }

    /** Pays a second's income on every twentieth tick. */
    public void execute(PayIncomeParams params) {
        if (params.serverTick() % Constants.Income.TICKS_PER_PAYOUT != 0) return;
        ChronicleRepository chronicle = params.chronicle();
        stamp(params);
        // bounded, so that a huge rate from a pack cannot wrap around
        long perMinute =
                Math.min(
                        rate.directPerMinute(chronicle),
                        Constants.Income.MOST_AMOUNT / Constants.Income.TICKS_PER_PAYOUT);
        long carry = chronicle.carry() + perMinute * Constants.Income.TICKS_PER_PAYOUT;
        long pay = carry / Constants.Income.TICKS_PER_MINUTE;
        chronicle.setCarry(carry % Constants.Income.TICKS_PER_MINUTE);
        if (pay > 0 && params.wallet().add(pay)) chronicle.addEarned(pay);
    }

    /**
     * Starts the clock of a capped story that has none and records a changed cap. A story that lost
     * its cap has what it stored paid to the wallet, which is retried while that is refused.
     */
    private void stamp(PayIncomeParams params) {
        ChronicleRepository chronicle = params.chronicle();
        for (StoryEntity g : stories.all()) {
            if (chronicle.owned(g.id()) == 0) continue;
            Optional<StoredIncomeEntity> stored = chronicle.stored(g.id());
            int cap = stores.capMinutes(g, chronicle.owned(g.id()));
            if (cap != 0) {
                if (stored.map(StoredIncomeEntity::capMinutes).orElse(0) != cap) {
                    stores.settle(chronicle, g, params.now());
                }
                continue;
            }
            // an uncapped story that was never stored needs no clock until a cap starts one
            if (stored.isEmpty()) continue;
            // kept current, so that a cap set later does not pay this time again
            StoredIncomeEntity counted = stores.at(chronicle, g, params.now());
            if (counted.amount() > 0 && params.wallet().add(counted.amount())) {
                chronicle.addEarned(counted.amount());
                counted = counted.collected();
            }
            // a fraction of one would never grow again here, so the carry pays it
            if (counted.amount() == 0) {
                chronicle.setCarry(chronicle.carry() + counted.amountTicks());
                counted = new StoredIncomeEntity(0, counted.settledAt(), 0);
            }
            chronicle.store(g.id(), counted);
        }
    }
}
