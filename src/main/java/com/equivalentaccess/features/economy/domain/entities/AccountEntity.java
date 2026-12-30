package com.equivalentaccess.features.economy.domain.entities;

import com.equivalentaccess.features.economy.domain.gateways.WalletGateway;
import com.equivalentaccess.features.economy.domain.repositories.AccountRepository;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** One player's balance and learned items. The balance never goes below zero or overflows. */
public final class AccountEntity implements WalletGateway {
    /** The saved values this account reads and writes through. */
    private final AccountRepository data;

    /** The account kept in {@code data}. */
    public AccountEntity(AccountRepository data) {
        this.data = data;
    }

    /** Money held. */
    public long balance() {
        return data.balance();
    }

    /** Takes the money when it is there; a price of nothing is always paid. */
    @Override
    public boolean tryCharge(long amount) {
        if (amount <= 0) return true;
        long balance = data.balance();
        if (balance < amount) return false;
        data.setBalance(balance - amount);
        return true;
    }

    /**
     * Adds the money, or nothing: a negative amount and one that would pass the largest balance are
     * refused, so that whoever pays knows not to take anything for it.
     */
    @Override
    public boolean add(long amount) {
        if (amount < 0 || amount > Long.MAX_VALUE - data.balance()) return false;
        if (amount > 0) data.setBalance(data.balance() + amount);
        return true;
    }

    /** Makes the balance this much; a negative one is refused. */
    public boolean set(long amount) {
        if (amount < 0) return false;
        data.setBalance(amount);
        return true;
    }

    /** The items shown first. */
    public Set<String> favourites() {
        return data.favourites();
    }

    /** The items that must not be sold. */
    public Set<String> locked() {
        return data.locked();
    }

    /** Makes a learned item a favourite, or no longer one; an unlearned item stays as it is. */
    public void toggleFavourite(String itemId) {
        if (knows(itemId)) data.setFavourites(toggled(data.favourites(), itemId));
    }

    /** Locks an item against selling, or unlocks it. */
    public void toggleLock(String itemId) {
        data.setLocked(toggled(data.locked(), itemId));
    }

    /** A copy of the set with the item added, or removed if it was there. */
    private static Set<String> toggled(Set<String> ids, String itemId) {
        Set<String> changed = new HashSet<>(ids);
        if (!changed.remove(itemId)) changed.add(itemId);
        return changed;
    }

    /** Every learned item id. */
    public Set<String> learned() {
        return data.learned();
    }

    /** True when the item has been learned. */
    public boolean knows(String itemId) {
        return data.learned().contains(itemId);
    }

    /** Learns the items and returns how many were new. */
    public int learn(Collection<String> itemIds) {
        Set<String> fresh = new HashSet<>(itemIds);
        fresh.removeAll(data.learned());
        if (!fresh.isEmpty()) data.addLearned(fresh);
        return fresh.size();
    }
}
