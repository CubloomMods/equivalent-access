package com.equivalentaccess.features.income.domain;

import java.util.Optional;

/** What one player owns and has earned. */
public interface Estate {
    /** How many of this generator the player owns. */
    int owned(String generatorId);

    /** Generators owned in total. */
    int totalOwned();

    /** Adds one generator. */
    void add(String generatorId);

    /** copper the estate has ever paid. */
    long earned();

    /** Counts copper as earned. */
    void addEarned(long copper);

    /** The fraction not yet paid, in copper-ticks. */
    long carry();

    /** Keeps a new fraction. */
    void setCarry(long copperTicks);

    /** What this generator holds, if anything was counted yet. */
    Optional<StoredIncome> stored(String generatorId);

    /** Saves what this generator holds. */
    void store(String generatorId, StoredIncome stored);
}
