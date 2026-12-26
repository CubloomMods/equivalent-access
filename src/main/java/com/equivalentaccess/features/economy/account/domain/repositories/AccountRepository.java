package com.equivalentaccess.features.economy.account.domain.repositories;

import java.util.Set;

/** Where one player's balance and learned items are kept. */
public interface AccountRepository {
    /** Copper held. */
    long balance();

    /** Keeps a new balance. */
    void setBalance(long copper);

    /** The ids of the learned items. */
    Set<String> learned();

    /** Keeps more learned items. */
    void addLearned(Set<String> itemIds);

    /** The items the player put first. */
    Set<String> favourites();

    /** Keeps a new set of favourites. */
    void setFavourites(Set<String> itemIds);

    /** The items the player keeps from being sold. */
    Set<String> locked();

    /** Keeps a new set of locked items. */
    void setLocked(Set<String> itemIds);
}
