package com.equivalentaccess.features.economy.domain.entities;

import java.util.Map;

/**
 * The prices a pack gives, one for each item whether it names the item or a tag of it.
 *
 * @param prices by item id, 0 meaning it cannot be traded
 * @param tags by item id, the tag its price comes from; an item the pack names has none
 */
public record PackPricesEntity(Map<String, Long> prices, Map<String, String> tags) {
    /** Keeps its own copies. */
    public PackPricesEntity {
        prices = Map.copyOf(prices);
        tags = Map.copyOf(tags);
    }

    /** Whether the pack prices the item by its own name. */
    public boolean named(String itemId) {
        return prices.containsKey(itemId) && !tags.containsKey(itemId);
    }
}
