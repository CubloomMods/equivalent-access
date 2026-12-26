package com.equivalentaccess.features.income.domain;

import com.equivalentaccess.core.constants.IncomeConstants;

/** What a player's holdings hold, under the pack's caps. */
public final class HoldingStores {
    /** Where the pack's default cap comes from. */
    private final IncomeSettingsRepository settings;

    /** Reads the default cap from the settings each time, so a reload applies. */
    public HoldingStores(IncomeSettingsRepository settings) {
        this.settings = settings;
    }

    /** How many minutes of income this holding holds; 0 for no cap. */
    public int capMinutes(Holding holding, int owned) {
        return holding.capMinutesAt(owned, settings.get().capMinutes());
    }

    /** The most that many of a holding store; 0 when it pays straight out. */
    public long capacity(Holding holding, int owned) {
        long perMinute = holding.incomeOf(owned);
        int minutes = capMinutes(holding, owned);
        long most = IncomeConstants.MOST_COPPER;
        return minutes > 0 && perMinute > most / minutes ? most : perMinute * minutes;
    }

    /** What is stored at {@code now}, without saving it. */
    public StoredIncome at(Estate estate, Holding holding, long now) {
        return estate.stored(holding.id())
                .orElseGet(() -> new StoredIncome(0, now))
                .grownTo(
                        now,
                        holding.incomeOf(estate.owned(holding.id())),
                        capMinutes(holding, estate.owned(holding.id())));
    }

    /** Saves what is stored at {@code now}; call it before the number owned changes. */
    public void settle(Estate estate, Holding holding, long now) {
        estate.store(holding.id(), at(estate, holding, now));
    }
}
