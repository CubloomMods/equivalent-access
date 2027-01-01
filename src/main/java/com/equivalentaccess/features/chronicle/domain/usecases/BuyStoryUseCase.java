package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.chronicle.domain.entities.IncomeSettingsEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.IncomeSettingsRepository;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import java.util.Optional;

/** Buys one, a bulk or all affordable of a story with money. */
public final class BuyStoryUseCase {
    /** The stories that exist. */
    private final StoryRepository stories;

    /** Settled before the number owned changes. */
    private final StoryStoresService stores;

    /** How much the pack lets one purchase buy. */
    private final IncomeSettingsRepository settings;

    /** Sells the stories of {@code stories}. */
    public BuyStoryUseCase(
            StoryRepository stories, StoryStoresService stores, IncomeSettingsRepository settings) {
        this.stories = stories;
        this.stores = stores;
        this.settings = settings;
    }

    /** Buys it, or says why not and changes nothing. */
    public Optional<Failure> execute(BuyStoryParams params) {
        Optional<StoryEntity> found = stories.find(params.storyId());
        if (found.isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        StoryEntity story = found.get();
        int owned = params.chronicle().owned(params.storyId());
        int room = story.room(owned);
        if (room == 0) return Failure.of(Enums.FailureReason.LIMIT_REACHED);
        IncomeSettingsEntity limits = settings.get();
        int count =
                switch (params.amount()) {
                    case ONE -> 1;
                    case BULK -> Math.min(limits.bulk(), room);
                    case ALL ->
                            story.quote(
                                            owned,
                                            params.balance(),
                                            Math.min(limits.mostPerPurchase(), room))
                                    .count();
                };
        // costOf stops at the most money, so a dearer purchase would be sold short
        boolean tooDear = story.quote(owned, Constants.Income.MOST_AMOUNT, count).count() < count;
        if (count == 0 || tooDear || !params.wallet().tryCharge(story.costOf(owned, count))) {
            return Failure.of(Enums.FailureReason.CANNOT_AFFORD);
        }
        stores.settle(params.chronicle(), story, params.now());
        params.chronicle().add(params.storyId(), count);
        return Optional.empty();
    }
}
