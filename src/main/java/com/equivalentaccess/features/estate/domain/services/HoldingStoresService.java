package com.equivalentaccess.features.estate.domain.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.estate.domain.entities.HoldingEntity;
import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;
import com.equivalentaccess.features.estate.domain.repositories.IncomeSettingsRepository;

/** What a player's holdings hold, under the pack's caps. */
public final class HoldingStoresService {
    /** Where the pack's default cap comes from. */
    private final IncomeSettingsRepository settings;

    /** Reads the default cap from the settings each time, so a reload applies. */
    public HoldingStoresService(IncomeSettingsRepository settings) {
        this.settings = settings;
    }

    /** How many minutes of income this holding holds; 0 for no cap. */
    public int capMinutes(HoldingEntity holding, int owned) {
        return holding.capMinutesAt(owned, settings.get().capMinutes());
    }

    /** The most that many of a holding store; 0 when it pays straight out. */
    public long capacity(HoldingEntity holding, int owned) {
        long perMinute = holding.incomeOf(owned);
        int minutes = capMinutes(holding, owned);
        // a store counts in copper-ticks, so it cannot fill past this
        long most = Long.MAX_VALUE / Constants.Income.TICKS_PER_MINUTE;
        return minutes > 0 && perMinute > most / minutes ? most : perMinute * minutes;
    }

    /** What is stored at {@code now}, without saving it. */
    public StoredIncomeEntity at(EstateRepository estate, HoldingEntity holding, long now) {
        return estate.stored(holding.id())
                .orElseGet(() -> new StoredIncomeEntity(0, now, 0))
                .grownTo(
                        now,
                        holding.incomeOf(estate.owned(holding.id())),
                        capMinutes(holding, estate.owned(holding.id())));
    }

    /** Saves what is stored at {@code now}; call it before the number owned changes. */
    public void settle(EstateRepository estate, HoldingEntity holding, long now) {
        estate.store(holding.id(), at(estate, holding, now));
    }
}
