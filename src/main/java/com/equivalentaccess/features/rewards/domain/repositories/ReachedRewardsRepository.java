package com.equivalentaccess.features.rewards.domain.repositories;

import java.util.Set;

/** Which rewards one player has reached. */
public interface ReachedRewardsRepository {
    /** The ids reached so far. */
    Set<String> ids();

    /** Keeps a reward from being granted again. */
    public void add(String id);
}
