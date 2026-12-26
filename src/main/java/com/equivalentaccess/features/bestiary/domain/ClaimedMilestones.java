package com.equivalentaccess.features.bestiary.domain;

/** Which milestone rewards one player already had. */
public interface ClaimedMilestones {
    /** Whether the reward under this key was given. */
    boolean claimed(String key);

    /** Remembers that it was. */
    void claim(String key);
}
