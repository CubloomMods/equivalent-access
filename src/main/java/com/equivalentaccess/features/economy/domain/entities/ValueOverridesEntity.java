package com.equivalentaccess.features.economy.domain.entities;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What a pack changes about item values: a price as a whole number, 0 meaning the item cannot be
 * traded, and what selling an item teaches.
 *
 * @param items by item id
 * @param tags by item tag id, without the {@code #}; an item listed by id beats its tags
 * @param learns by item id, the item its sale teaches, empty for nothing
 * @param rules by item id or {@code #} and a tag id, what the data on a stack changes
 * @param builtInValues whether the values the mod ships count
 */
public record ValueOverridesEntity(
        Map<String, Long> items,
        Map<String, Long> tags,
        Map<String, Optional<String>> learns,
        boolean builtInValues,
        Map<String, List<ValueRuleEntity>> rules) {
    /** No changes. */
    public static final ValueOverridesEntity NONE =
            new ValueOverridesEntity(Map.of(), Map.of(), Map.of());

    /** Changes without rules. */
    public ValueOverridesEntity(
            Map<String, Long> items,
            Map<String, Long> tags,
            Map<String, Optional<String>> learns,
            boolean builtInValues) {
        this(items, tags, learns, builtInValues, Map.of());
    }

    /** Changes on top of the values the mod ships. */
    public ValueOverridesEntity(
            Map<String, Long> items, Map<String, Long> tags, Map<String, Optional<String>> learns) {
        this(items, tags, learns, true);
    }

    /** Keeps its own copies. */
    public ValueOverridesEntity {
        items = Map.copyOf(items);
        tags = Map.copyOf(tags);
        learns = Map.copyOf(learns);
        rules = Map.copyOf(rules);
    }
}
