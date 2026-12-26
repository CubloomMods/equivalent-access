package com.equivalentaccess.features.milestones.domain;

import java.util.Set;

/** Which milestones one player has reached. */
public interface ReachedMilestones {
    /** The ids reached so far. */
    Set<String> ids();

    /** Keeps a milestone from being granted again. */
    void add(String id);
}
