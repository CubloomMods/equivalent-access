package com.equivalentaccess.features.milestone.domain;

/** The milestones the pack defines. */
public interface MilestoneRepository {
    /** The milestones as they are now. */
    MilestoneSet current();
}
