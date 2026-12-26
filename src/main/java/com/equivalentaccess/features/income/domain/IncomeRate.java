package com.equivalentaccess.features.income.domain;

import com.equivalentaccess.core.constants.IncomeConstants;

/** What an estate pays per minute: the pack's base income plus every generator owned. */
public final class IncomeRate {
    /** The generators that exist. */
    private final GeneratorRepository generators;

    /** The pack's income settings. */
    private final IncomeSettingsRepository settings;

    /** Reads generators and the base income from the two repositories. */
    public IncomeRate(GeneratorRepository generators, IncomeSettingsRepository settings) {
        this.generators = generators;
        this.settings = settings;
    }

    /** Copper per minute. */
    public long perMinute(Estate estate) {
        long rate = Math.min(settings.get().baseCoinsPerMinute(), IncomeConstants.MOST_COPPER);
        for (Generator g : generators.all()) {
            rate = Math.min(rate + g.incomeOf(estate.owned(g.id())), IncomeConstants.MOST_COPPER);
        }
        return rate;
    }

    /** Copper per minute paid straight out: the base and the generators that have no cap. */
    public long directPerMinute(Estate estate) {
        IncomeSettings current = settings.get();
        long rate = Math.min(current.baseCoinsPerMinute(), IncomeConstants.MOST_COPPER);
        for (Generator g : generators.all()) {
            if (g.capMinutes().orElse(current.capMinutes()) != 0) continue;
            rate = Math.min(rate + g.incomeOf(estate.owned(g.id())), IncomeConstants.MOST_COPPER);
        }
        return rate;
    }
}
