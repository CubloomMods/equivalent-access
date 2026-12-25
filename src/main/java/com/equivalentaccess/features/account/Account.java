package com.equivalentaccess.features.account;

import com.equivalentaccess.shared.economy.Wallet;
import com.equivalentaccess.shared.money.Pricing;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** One player's balance and learned items. The balance never goes below zero or overflows. */
public final class Account implements Wallet {
    private final AccountData data;

    /** The account kept in {@code data}. */
    public Account(AccountData data) {
        this.data = data;
    }

    /** Copper held. */
    public long balance() {
        return data.balance();
    }

    /** Takes the copper when it is there; a price of nothing is always paid. */
    @Override
    public boolean tryCharge(long copper) {
        if (copper <= 0) return true;
        long balance = data.balance();
        if (balance < copper) return false;
        data.setBalance(balance - copper);
        return true;
    }

    /** Adds the copper, staying at the largest amount that can be held. */
    @Override
    public boolean add(long copper) {
        if (copper < 0) return false;
        if (copper > 0) data.setBalance(Pricing.sum(data.balance(), copper));
        return true;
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
