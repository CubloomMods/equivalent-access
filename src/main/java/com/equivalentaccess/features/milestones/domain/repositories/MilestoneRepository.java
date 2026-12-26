package com.equivalentaccess.features.milestones.domain.repositories;

import com.equivalentaccess.features.milestones.domain.entities.MilestoneSetEntity;

/** The milestones the pack defines. */
public interface MilestoneRepository {
    /** The milestones as they are now. */
    MilestoneSetEntity current();
}
