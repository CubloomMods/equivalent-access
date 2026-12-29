package com.equivalentaccess.features.economy.domain.entities;

import java.util.Map;

/**
 * What a pack changes about item values: a price as a whole number, 0 meaning the item cannot be
 * traded, or the item another one trades as.
 *
 * @param items by item id
 * @param tags by item tag id, without the {@code #}; an item listed by id beats its tags
 * @param sellsAs by item id, the item it trades as
 * @param builtInValues whether the values the mod ships count
 */
public record ValueOverridesEntity(
        Map<String, Long> items,
        Map<String, Long> tags,
        Map<String, String> sellsAs,
        boolean builtInValues) {
    /** No changes. */
    public static final ValueOverridesEntity NONE =
            new ValueOverridesEntity(Map.of(), Map.of(), Map.of());

    /** Changes on top of the values the mod ships. */
    public ValueOverridesEntity(
            Map<String, Long> items, Map<String, Long> tags, Map<String, String> sellsAs) {
        this(items, tags, sellsAs, true);
    }

    /** Keeps its own copies. */
    public ValueOverridesEntity {
        items = Map.copyOf(items);
        tags = Map.copyOf(tags);
        sellsAs = Map.copyOf(sellsAs);
    }
}
