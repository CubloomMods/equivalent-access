package com.equivalentaccess.features.chronicle.domain.services;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.IncomeSettingsRepository;

/** What a player's stories hold, under the pack's caps. */
public final class StoryStoresService {
    /** Where the pack's default cap comes from. */
    private final IncomeSettingsRepository settings;

    /** Reads the default cap from the settings each time, so a reload applies. */
    public StoryStoresService(IncomeSettingsRepository settings) {
        this.settings = settings;
    }

    /** How many minutes of income this story holds; 0 for no cap. */
    public int capMinutes(StoryEntity story, int owned) {
        return story.capMinutesAt(owned, settings.get().capMinutes());
    }

    /** The most that many of a story store; 0 when it pays straight out. */
    public long capacity(StoryEntity story, int owned) {
        long perMinute = story.incomeOf(owned);
        int minutes = capMinutes(story, owned);
        // a store counts in money-ticks, so it cannot fill past this
        long most = Long.MAX_VALUE / Constants.Income.TICKS_PER_MINUTE;
        return minutes > 0 && perMinute > most / minutes ? most : perMinute * minutes;
    }

    /** What is stored at {@code now}, without saving it. */
    public StoredIncomeEntity at(ChronicleRepository chronicle, StoryEntity story, long now) {
        return chronicle
                .stored(story.id())
                .orElseGet(() -> new StoredIncomeEntity(0, now, 0))
                .grownTo(
                        now,
                        story.incomeOf(chronicle.owned(story.id())),
                        capMinutes(story, chronicle.owned(story.id())));
    }

    /** Saves what is stored at {@code now}; call it before the number owned changes. */
    public void settle(ChronicleRepository chronicle, StoryEntity story, long now) {
        chronicle.store(story.id(), at(chronicle, story, now));
    }
}
