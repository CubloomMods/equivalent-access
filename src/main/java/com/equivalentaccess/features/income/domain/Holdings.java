package com.equivalentaccess.features.income.domain;

/** What a player's generators hold, under the pack's caps. */
public final class Holdings {
    /** Where the pack's default cap comes from. */
    private final IncomeSettingsRepository settings;

    /** Reads the default cap from the settings each time, so a reload applies. */
    public Holdings(IncomeSettingsRepository settings) {
        this.settings = settings;
    }

    /** How many minutes of income this generator holds; 0 for no cap. */
    public int capMinutes(Generator generator) {
        return generator.capMinutes().orElse(settings.get().capMinutes());
    }

    /** What is stored at {@code now}, without saving it. */
    public StoredIncome at(Estate estate, Generator generator, long now) {
        return estate.stored(generator.id())
                .orElseGet(() -> new StoredIncome(0, now))
                .grownTo(
                        now,
                        generator.incomeOf(estate.owned(generator.id())),
                        capMinutes(generator));
    }

    /** Saves what is stored at {@code now}; call it before the number owned changes. */
    public void settle(Estate estate, Generator generator, long now) {
        estate.store(generator.id(), at(estate, generator, now));
    }
}
