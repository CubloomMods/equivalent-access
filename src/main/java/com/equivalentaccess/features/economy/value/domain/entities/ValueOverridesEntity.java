package com.equivalentaccess.features.economy.value.domain.entities;

import java.util.Map;

/**
 * What a pack changes about item values: a price in whole copper, 0 meaning the item cannot be
 * traded, or the item another one trades as.
 *
 * @param items by item id
 * @param tags by item tag id, without the {@code #}; an item listed by id beats its tags
 * @param sellsAs by item id, the item it trades as
 */
public record ValueOverridesEntity(
        Map<String, Long> items, Map<String, Long> tags, Map<String, String> sellsAs) {
    /** No changes. */
    public static final ValueOverridesEntity NONE =
            new ValueOverridesEntity(Map.of(), Map.of(), Map.of());

    /** Keeps its own copies. */
    public ValueOverridesEntity {
        items = Map.copyOf(items);
        tags = Map.copyOf(tags);
        sellsAs = Map.copyOf(sellsAs);
    }
}
