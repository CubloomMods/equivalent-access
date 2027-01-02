package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Moves stored income into the owner's balance, all of it or nothing. */
public final class CollectIncomeUseCase {
    /** What can be collected from. */
    private final StoryRepository stories;

    /** What each of them holds. */
    private final StoryStoresService stores;

    /** Collects from the pack's stories. */
    public CollectIncomeUseCase(StoryRepository stories, StoryStoresService stores) {
        this.stories = stories;
        this.stores = stores;
    }

    /** Collects; with nothing stored it succeeds and changes nothing. */
    public Optional<Failure> execute(CollectIncomeParams params) {
        List<StoryEntity> chosen =
                params.storyId()
                        .map(id -> stories.find(id).stream().toList())
                        .orElseGet(stories::all);
        if (params.storyId().isPresent() && chosen.isEmpty()) {
            return Failure.of(Enums.FailureReason.NOT_FOUND);
        }
        Map<String, StoredIncomeEntity> left = new HashMap<>();
        long total = 0;
        for (StoryEntity g : chosen) {
            StoredIncomeEntity stored = stores.at(params.chronicle(), g, params.now());
            // what would pass the most money stays stored for the next time
            if (stored.amount() == 0 || stored.amount() > Constants.Income.MOST_AMOUNT - total) {
                continue;
            }
            total += stored.amount();
            left.put(g.id(), stored.collected());
        }
        if (total == 0) return Optional.empty();
        if (!params.wallet().add(total)) return Failure.of(Enums.FailureReason.REFUSED);
        left.forEach(params.chronicle()::store);
        params.chronicle().addEarned(total);
        return Optional.empty();
    }
}
