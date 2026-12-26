package com.equivalentaccess.features.estate.domain.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;
import com.equivalentaccess.features.estate.domain.repositories.HoldingRepository;
import com.equivalentaccess.features.estate.domain.repositories.IncomeSettingsRepository;

/** What an estate pays per minute: the pack's base income plus every holding owned. */
public final class IncomeRateService {
    /** The holdings that exist. */
    private final HoldingRepository holdings;

    /** The pack's income settings. */
    private final IncomeSettingsRepository settings;

    /** Reads holdings and the base income from the two repositories. */
    public IncomeRateService(HoldingRepository holdings, IncomeSettingsRepository settings) {
        this.holdings = holdings;
        this.settings = settings;
    }

    /** Copper per minute. */
    public long perMinute(EstateRepository estate) {
        long rate = Math.min(settings.get().baseIncome(), Constants.Income.MOST_COPPER);
        for (HoldingEntity g : holdings.all()) {
            rate = Math.min(rate + g.incomeOf(estate.owned(g.id())), Constants.Income.MOST_COPPER);
        }
        return rate;
    }

    /** Copper per minute paid straight out: the base and the holdings that have no cap. */
    public long directPerMinute(EstateRepository estate) {
        IncomeSettingsEntity current = settings.get();
        long rate = Math.min(current.baseIncome(), Constants.Income.MOST_COPPER);
        for (HoldingEntity g : holdings.all()) {
            if (g.capMinutesAt(estate.owned(g.id()), current.capMinutes()) != 0) continue;
            rate = Math.min(rate + g.incomeOf(estate.owned(g.id())), Constants.Income.MOST_COPPER);
        }
        return rate;
    }
}
