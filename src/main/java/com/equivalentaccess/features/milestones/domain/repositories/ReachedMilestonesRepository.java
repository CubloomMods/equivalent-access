package com.equivalentaccess.features.milestones.domain.repositories;

import java.util.Set;

/** Which milestones one player has reached. */
public interface ReachedMilestonesRepository {
    /** The ids reached so far. */
    Set<String> ids();

    /** Keeps a milestone from being granted again. */
    public void add(String id);
}
