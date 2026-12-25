package com.equivalentaccess.features.income.domain;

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
}
