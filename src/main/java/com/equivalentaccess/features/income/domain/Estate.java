package com.equivalentaccess.features.income.domain;

import java.util.Optional;

/** What one player owns and has earned. */
public interface Estate {
    /** How many of this holding the player owns. */
    int owned(String holdingId);

    /** Holdings owned in total. */
    int totalOwned();

    /** Adds one holding. */
    void add(String holdingId);

    /** copper the estate has ever paid. */
    long earned();

    /** Counts copper as earned. */
    void addEarned(long copper);

    /** The fraction not yet paid, in copper-ticks. */
    long carry();

    /** Keeps a new fraction. */
    void setCarry(long copperTicks);

    /** What this holding holds, if anything was counted yet. */
    Optional<StoredIncome> stored(String holdingId);

    /** Saves what this holding holds. */
    void store(String holdingId, StoredIncome stored);
}
