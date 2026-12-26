package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.Generator;
import com.equivalentaccess.features.income.domain.GeneratorRepository;
import com.equivalentaccess.features.income.domain.Holdings;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;

/**
 * Pays passive income every few ticks. The rate is per minute, so each payout adds rate times the
 * interval to a carry and pays the whole copper in it, which loses nothing to rounding.
 */
public final class PayIncomeUseCase {
    /** The pack's income settings. */
    private final IncomeSettingsRepository settings;

    /** What an estate earns. */
    private final IncomeRate rate;

    /** Whose stores are stamped. */
    private final GeneratorRepository generators;

    /** What each generator holds. */
    private final Holdings holdings;

    /** Pays at the interval of {@code settings} and the rate of {@code rate}. */
    public PayIncomeUseCase(
            IncomeSettingsRepository settings,
            IncomeRate rate,
            GeneratorRepository generators,
            Holdings holdings) {
        this.settings = settings;
        this.rate = rate;
        this.generators = generators;
        this.holdings = holdings;
    }

    /** Pays one interval's income if the tick is due. */
    public void execute(PayIncomeParams params) {
        IncomeSettings current = settings.get();
        if (!current.isDue(params.serverTick())) return;
        Estate estate = params.estate();
        stamp(estate, params.now());
        long carry = estate.carry() + rate.directPerMinute(estate) * current.intervalTicks();
        long pay = carry / IncomeConstants.TICKS_PER_MINUTE;
        estate.setCarry(carry % IncomeConstants.TICKS_PER_MINUTE);
        if (pay > 0 && params.wallet().add(pay)) estate.addEarned(pay);
    }

    /**
     * Starts the clock of a capped generator that has none, and keeps an uncapped one's current, so
     * that a cap set later does not pay that time again.
     */
    private void stamp(Estate estate, long now) {
        for (Generator g : generators.all()) {
            if (estate.owned(g.id()) == 0) continue;
            if (holdings.capMinutes(g) == 0 || estate.stored(g.id()).isEmpty()) {
                holdings.settle(estate, g, now);
            }
        }
    }
}
