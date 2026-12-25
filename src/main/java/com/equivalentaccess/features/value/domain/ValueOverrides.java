package com.equivalentaccess.features.value.domain;

import java.util.Map;

/**
 * What a pack changes about item values, in whole copper; 0 means the item cannot be traded.
 *
 * @param items by item id
 * @param tags by item tag id, without the {@code #}; an item listed by id beats its tags
 */
public record ValueOverrides(Map<String, Long> items, Map<String, Long> tags) {
    /** No changes. */
    public static final ValueOverrides NONE = new ValueOverrides(Map.of(), Map.of());

    /** Keeps its own copies. */
    public ValueOverrides {
        items = Map.copyOf(items);
        tags = Map.copyOf(tags);
    }
}
