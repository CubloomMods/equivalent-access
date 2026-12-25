package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.IncomeRate;
import com.equivalentaccess.features.income.domain.IncomeSettingsRepository;

/**
 * Pays passive income every few ticks. The rate is per minute, so each payout adds rate times the
 * interval to a carry and pays the whole EMC in it, which loses nothing to rounding.
 */
public final class PayIncomeUseCase {
    private final IncomeSettingsRepository settings;
    private final IncomeRate rate;

    /** Pays at the interval of {@code settings} and the rate of {@code rate}. */
    public PayIncomeUseCase(IncomeSettingsRepository settings, IncomeRate rate) {
        this.settings = settings;
        this.rate = rate;
    }

    /** True when this tick pays. */
    public boolean isDue(int serverTick) {
        return serverTick % settings.get().intervalTicks() == 0;
    }

    /** Pays one interval's income if the tick is due. */
    public void execute(PayIncomeParams params) {
        if (!isDue(params.serverTick())) return;
        Estate estate = params.estate();
        long carry = estate.carry() + rate.perMinute(estate) * settings.get().intervalTicks();
        long pay = carry / IncomeConstants.TICKS_PER_MINUTE;
        estate.setCarry(carry % IncomeConstants.TICKS_PER_MINUTE);
        if (pay > 0 && params.wallet().add(pay)) estate.addEarned(pay);
    }
}
