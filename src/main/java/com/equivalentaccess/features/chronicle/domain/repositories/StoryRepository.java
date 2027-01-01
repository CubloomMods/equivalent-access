package com.equivalentaccess.features.chronicle.domain.repositories;

import com.equivalentaccess.features.chronicle.domain.entities.StoryEntity;
import java.util.List;
import java.util.Optional;

/** The stories the pack defines. */
public interface StoryRepository {
    /** Every story, in the order the pack lists them. */
    List<StoryEntity> all();

    /** The story with this id. */
    default Optional<StoryEntity> find(String id) {
        return all().stream().filter(g -> g.id().equals(id)).findFirst();
    }
}
