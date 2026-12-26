package com.equivalentaccess.features.codex.shop.domain.gateways;

import com.equivalentaccess.features.codex.shop.domain.entities.ShopEntryEntity;

/** The item a shop entry hands over. */
public interface GoodsGateway {
    /** True when the entry's stack is something the game knows. */
    boolean exists(ShopEntryEntity entry);

    /** Puts the stack in the buyer's inventory, or drops it when there is no room. */
    void give(ShopEntryEntity entry);
}
