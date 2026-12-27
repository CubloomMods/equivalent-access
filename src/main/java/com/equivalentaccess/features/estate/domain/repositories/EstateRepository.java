package com.equivalentaccess.features.estate.domain.repositories;

import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import java.util.Optional;

/** What one player owns and has earned. */
public interface EstateRepository {
    /** How many of this holding the player owns. */
    public int owned(String holdingId);

    /** Holdings owned in total. */
    int totalOwned();

    /** Adds that many of a holding in one change. */
    public void add(String holdingId, int count);

    /** copper the estate has ever paid. */
    long earned();

    /** Counts copper as earned. */
    void addEarned(long copper);

    /** The fraction not yet paid, in copper-ticks. */
    long carry();

    /** Keeps a new fraction. */
    void setCarry(long copperTicks);

    /** What this holding holds, if anything was counted yet. */
    Optional<StoredIncomeEntity> stored(String holdingId);

    /** Saves what this holding holds. */
    void store(String holdingId, StoredIncomeEntity stored);
}
