package com.equivalentaccess.features.bestiary.domain.repositories;

/** Which milestone rewards one player already had. */
public interface ClaimedMilestonesRepository {
    /** Whether the reward under this key was given. */
    boolean claimed(String key);

    /** Remembers that it was. */
    void claim(String key);
}
