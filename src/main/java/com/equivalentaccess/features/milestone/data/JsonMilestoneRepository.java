package com.equivalentaccess.features.milestone.data;

import com.equivalentaccess.features.milestone.domain.MilestoneRepository;
import com.equivalentaccess.features.milestone.domain.MilestoneSet;
import com.equivalentaccess.shared.config.ReloadingConfig;

/** The milestones of {@code milestones.json}. */
public final class JsonMilestoneRepository implements MilestoneRepository {
    private final ReloadingConfig<MilestoneSetModel, MilestoneSet> config;

    /** Serves what {@code config} holds. */
    public JsonMilestoneRepository(ReloadingConfig<MilestoneSetModel, MilestoneSet> config) {
        this.config = config;
    }

    /** The milestones of the last good read. */
    @Override
    public MilestoneSet current() {
        return config.get();
    }
}
