package com.equivalentaccess.features.account;

import java.util.List;
import java.util.Set;

/** What the client was last told about its own account. Holds no authority. */
public final class ClientAccount {
    private long balance;
    private Set<String> learned = Set.of();
    private int revision;

    /** Copper held. */
    public long balance() {
        return balance;
    }

    /** The learned item ids. */
    public Set<String> learned() {
        return learned;
    }

    /** A number that grows whenever the learned items change. */
    public int revision() {
        return revision;
    }

    void setBalance(long copper) {
        balance = copper;
    }

    void setLearned(List<String> itemIds) {
        learned = Set.copyOf(itemIds);
        revision++;
    }
}
