package com.equivalentaccess.features.income.domain;

import com.equivalentaccess.core.constants.IncomeConstants;

/** What an estate pays per minute: the pack's base income plus every holding owned. */
public final class IncomeRate {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** The pack's income settings. */
    private final IncomeSettingsRepository settings;

    /** Reads holdings and the base income from the two repositories. */
    public IncomeRate(HoldingRepository holdings, IncomeSettingsRepository settings) {
        this.holdings = holdings;
        this.settings = settings;
    }

    /** Copper per minute. */
    public long perMinute(Estate estate) {
        long rate = Math.min(settings.get().baseIncome(), IncomeConstants.MOST_COPPER);
        for (Holding g : holdings.all()) {
            rate = Math.min(rate + g.incomeOf(estate.owned(g.id())), IncomeConstants.MOST_COPPER);
        }
        return rate;
    }

    /** Copper per minute paid straight out: the base and the holdings that have no cap. */
    public long directPerMinute(Estate estate) {
        IncomeSettings current = settings.get();
        long rate = Math.min(current.baseIncome(), IncomeConstants.MOST_COPPER);
        for (Holding g : holdings.all()) {
            if (g.capMinutesAt(estate.owned(g.id()), current.capMinutes()) != 0) continue;
            rate = Math.min(rate + g.incomeOf(estate.owned(g.id())), IncomeConstants.MOST_COPPER);
        }
        return rate;
    }
}
