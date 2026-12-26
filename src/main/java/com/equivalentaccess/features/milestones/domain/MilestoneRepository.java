package com.equivalentaccess.features.milestones.domain;

/** The milestones the pack defines. */
public interface MilestoneRepository {
    /** The milestones as they are now. */
    MilestoneSet current();
}
