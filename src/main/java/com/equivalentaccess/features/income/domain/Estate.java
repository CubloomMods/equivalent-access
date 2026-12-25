package com.equivalentaccess.features.income.domain;

/** What one player owns and has earned. */
public interface Estate {
    /** How many of this generator the player owns. */
    int owned(String generatorId);

    /** Generators owned in total. */
    int totalOwned();

    /** Adds one generator. */
    void add(String generatorId);

    /** EMC the estate has ever paid. */
    long earned();

    /** Counts EMC as earned. */
    void addEarned(long emc);

    /** The fraction not yet paid, in EMC-ticks. */
    long carry();

    /** Keeps a new fraction. */
    void setCarry(long emcTicks);
}
