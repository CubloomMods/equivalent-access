package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.core.errors.Failure;
import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.StoryRepository;
import com.equivalentaccess.features.chronicle.domain.services.StoryStoresService;
import java.util.Optional;

/** Gives a story for free, as keepsakes do. */
public final class GrantStoryUseCase {
    /** The stories that exist. */
    private final StoryRepository stories;

    /** Settled before the number owned changes. */
    private final StoryStoresService stores;

    /** Grants the stories of {@code stories}. */
    public GrantStoryUseCase(StoryRepository stories, StoryStoresService stores) {
        this.stories = stories;
        this.stores = stores;
    }

    /** Gives one more, or says why not and changes nothing. */
    public Optional<Failure> execute(GrantStoryParams params) {
        Optional<StoryEntity> found = stories.find(params.storyId());
        if (found.isEmpty()) return Failure.of(Enums.FailureReason.NOT_FOUND);
        StoryEntity story = found.get();
        if (story.room(params.chronicle().owned(story.id())) == 0) {
            return Failure.of(Enums.FailureReason.LIMIT_REACHED);
        }
        stores.settle(params.chronicle(), story, params.now());
        params.chronicle().add(story.id(), 1);
        return Optional.empty();
    }
}
