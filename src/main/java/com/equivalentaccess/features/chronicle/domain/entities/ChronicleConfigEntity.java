package com.equivalentaccess.features.chronicle.domain.entities;

import java.util.List;

/**
 * Everything a pack says about the Chronicle.
 *
 * @param settings the base income and the default cap
 * @param stories what players can buy
 */
public record ChronicleConfigEntity(IncomeSettingsEntity settings, List<StoryEntity> stories) {
    /** Keeps its own copy of the stories. */
    public ChronicleConfigEntity {
        stories = List.copyOf(stories);
    }
}
