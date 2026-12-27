package com.equivalentaccess.features.estate.domain.usecases;

import com.equivalentaccess.features.estate.domain.entities.StoredIncomeEntity;
import com.equivalentaccess.features.estate.domain.repositories.EstateRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** An estate kept in memory. */
final class FakeEstate implements EstateRepository {
    /** Holdings owned by id. */
    final Map<String, Integer> owned = new HashMap<>();

    /** The count of each call that added holdings. */
    final List<Integer> added = new ArrayList<>();

    /** Everything earned so far. */
    long earned;

    /** The fraction of a copper not yet paid. */
    long carry;

    /** Test double: the count kept in memory. */
    @Override
    public int owned(String holdingId) {
        return owned.getOrDefault(holdingId, 0);
    }

    /** Test double: the sum of the counts. */
    @Override
    public int totalOwned() {
        return owned.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** Test double: counts that many more and keeps the call. */
    @Override
    public void add(String holdingId, int count) {
        added.add(count);
        owned.merge(holdingId, count, Integer::sum);
    }

    /** Test double: the total kept in memory. */
    @Override
    public long earned() {
        return earned;
    }

    /** Test double: adds to the total. */
    @Override
    public void addEarned(long copper) {
        earned += copper;
    }

    /** Test double: the fraction kept in memory. */
    @Override
    public long carry() {
        return carry;
    }

    /** Test double: keeps the fraction. */
    @Override
    public void setCarry(long copperTicks) {
        carry = copperTicks;
    }

    /** What each holding holds. */
    final Map<String, StoredIncomeEntity> stores = new HashMap<>();

    /** Test double: the store kept in memory. */
    @Override
    public Optional<StoredIncomeEntity> stored(String holdingId) {
        return Optional.ofNullable(stores.get(holdingId));
    }

    /** Test double: keeps the store. */
    @Override
    public void store(String holdingId, StoredIncomeEntity stored) {
        stores.put(holdingId, stored);
    }
}
