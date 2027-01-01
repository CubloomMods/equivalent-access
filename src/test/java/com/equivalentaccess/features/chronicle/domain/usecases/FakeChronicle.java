package com.equivalentaccess.features.chronicle.domain.usecases;

import com.equivalentaccess.features.chronicle.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.chronicle.domain.repositories.ChronicleRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** A chronicle kept in memory. */
final class FakeChronicle implements ChronicleRepository {
    /** Stories owned by id. */
    final Map<String, Integer> owned = new HashMap<>();

    /** The count of each call that added stories. */
    final List<Integer> added = new ArrayList<>();

    /** Everything earned so far. */
    long earned;

    /** The fraction of one not yet paid. */
    long carry;

    /** Test double: the count kept in memory. */
    @Override
    public int owned(String storyId) {
        return owned.getOrDefault(storyId, 0);
    }

    /** Test double: the sum of the counts. */
    @Override
    public int totalOwned() {
        return owned.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** Test double: counts that many more and keeps the call. */
    @Override
    public void add(String storyId, int count) {
        added.add(count);
        owned.merge(storyId, count, Integer::sum);
    }

    /** Test double: the total kept in memory. */
    @Override
    public long earned() {
        return earned;
    }

    /** Test double: adds to the total. */
    @Override
    public void addEarned(long amount) {
        earned += amount;
    }

    /** Test double: the fraction kept in memory. */
    @Override
    public long carry() {
        return carry;
    }

    /** Test double: keeps the fraction. */
    @Override
    public void setCarry(long amountTicks) {
        carry = amountTicks;
    }

    /** What each story holds. */
    final Map<String, StoredIncomeEntity> stores = new HashMap<>();

    /** Test double: the store kept in memory. */
    @Override
    public Optional<StoredIncomeEntity> stored(String storyId) {
        return Optional.ofNullable(stores.get(storyId));
    }

    /** Test double: keeps the store. */
    @Override
    public void store(String storyId, StoredIncomeEntity stored) {
        stores.put(storyId, stored);
    }
}
