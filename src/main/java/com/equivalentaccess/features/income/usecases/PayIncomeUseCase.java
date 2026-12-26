package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Estate;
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

    /** Pays at the interval of {@code settings} and the rate of {@code rate}. */
    public PayIncomeUseCase(IncomeSettingsRepository settings, IncomeRate rate) {
        this.settings = settings;
        this.rate = rate;
    }

    /** Pays one interval's income if the tick is due. */
    public void execute(PayIncomeParams params) {
        IncomeSettings current = settings.get();
        if (!current.isDue(params.serverTick())) return;
        Estate estate = params.estate();
        long carry = estate.carry() + rate.perMinute(estate) * current.intervalTicks();
        long pay = carry / IncomeConstants.TICKS_PER_MINUTE;
        estate.setCarry(carry % IncomeConstants.TICKS_PER_MINUTE);
        if (pay > 0 && params.wallet().add(pay)) estate.addEarned(pay);
    }
}
