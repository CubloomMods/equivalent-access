package com.equivalentaccess.features.account;

import java.util.Set;

/** Where one player's balance and learned items are kept. */
public interface AccountData {
    /** Copper held. */
    long balance();

    /** Keeps a new balance. */
    void setBalance(long copper);

    /** The ids of the learned items. */
    Set<String> learned();

    /** Keeps more learned items. */
    void addLearned(Set<String> itemIds);
}
