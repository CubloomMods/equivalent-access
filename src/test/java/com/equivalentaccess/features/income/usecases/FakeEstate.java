package com.equivalentaccess.features.income.usecases;

import com.equivalentaccess.features.income.domain.Estate;
import com.equivalentaccess.features.income.domain.StoredIncome;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** An estate kept in memory. */
final class FakeEstate implements Estate {
    /** Generators owned by id. */
    final Map<String, Integer> owned = new HashMap<>();

    /** Everything earned so far. */
    long earned;

    /** The fraction of a copper not yet paid. */
    long carry;

    /** Test double: the count kept in memory. */
    @Override
    public int owned(String generatorId) {
        return owned.getOrDefault(generatorId, 0);
    }

    /** Test double: the sum of the counts. */
    @Override
    public int totalOwned() {
        return owned.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** Test double: counts one more. */
    @Override
    public void add(String generatorId) {
        owned.merge(generatorId, 1, Integer::sum);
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

    /** What each generator holds. */
    final Map<String, StoredIncome> stores = new HashMap<>();

    /** Test double: the store kept in memory. */
    @Override
    public Optional<StoredIncome> stored(String generatorId) {
        return Optional.ofNullable(stores.get(generatorId));
    }

    /** Test double: keeps the store. */
    @Override
    public void store(String generatorId, StoredIncome stored) {
        stores.put(generatorId, stored);
    }
}
