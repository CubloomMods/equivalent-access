package com.equivalentaccess.features.chronicle.domain.repositories;

import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import java.util.Optional;

/** What one player owns and has earned. */
public interface ChronicleRepository {
    /** How many of this story the player owns. */
    public int owned(String storyId);

    /** Stories owned in total. */
    int totalOwned();

    /** Adds that many of a story in one change. */
    public void add(String storyId, int count);

    /** Money the chronicle has ever paid. */
    long earned();

    /** Counts money as earned. */
    void addEarned(long amount);

    /** The fraction not yet paid, in money-ticks. */
    long carry();

    /** Keeps a new fraction. */
    void setCarry(long amountTicks);

    /** What this story holds, if anything was counted yet. */
    Optional<StoredIncomeEntity> stored(String storyId);

    /** Saves what this story holds. */
    void store(String storyId, StoredIncomeEntity stored);
}
