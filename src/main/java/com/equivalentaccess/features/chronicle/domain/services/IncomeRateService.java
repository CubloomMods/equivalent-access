package com.equivalentaccess.features.chronicle.domain.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;

/** What a chronicle pays per minute: the pack's base income plus every story owned. */
public final class IncomeRateService {
    /** The stories that exist. */
    private final StoryRepository stories;

    /** The pack's income settings. */
    private final IncomeSettingsRepository settings;

    /** Reads stories and the base income from the two repositories. */
    public IncomeRateService(StoryRepository stories, IncomeSettingsRepository settings) {
        this.stories = stories;
        this.settings = settings;
    }

    /** Money per minute. */
    public long perMinute(ChronicleRepository chronicle) {
        long rate = Math.min(settings.get().baseIncome(), Constants.Income.MOST_AMOUNT);
        for (StoryEntity g : stories.all()) {
            rate =
                    Math.min(
                            rate + g.incomeOf(chronicle.owned(g.id())),
                            Constants.Income.MOST_AMOUNT);
        }
        return rate;
    }

    /** Money per minute paid straight out: the base and the stories that have no cap. */
    public long directPerMinute(ChronicleRepository chronicle) {
        IncomeSettingsEntity current = settings.get();
        long rate = Math.min(current.baseIncome(), Constants.Income.MOST_AMOUNT);
        for (StoryEntity g : stories.all()) {
            if (g.capMinutesAt(chronicle.owned(g.id()), current.capMinutes()) != 0) continue;
            rate =
                    Math.min(
                            rate + g.incomeOf(chronicle.owned(g.id())),
                            Constants.Income.MOST_AMOUNT);
        }
        return rate;
    }
}
