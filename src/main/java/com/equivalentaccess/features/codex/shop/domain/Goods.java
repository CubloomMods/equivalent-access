package com.equivalentaccess.features.codex.shop.domain;

/** The item a shop entry hands over. */
public interface Goods {
    /** True when the entry's stack is something the game knows. */
    boolean exists(ShopEntry entry);

    /** Puts the stack in the buyer's inventory, or drops it when there is no room. */
    void give(ShopEntry entry);
}
