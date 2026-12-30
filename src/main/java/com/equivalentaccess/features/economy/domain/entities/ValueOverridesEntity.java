package com.equivalentaccess.features.economy.domain.entities;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a pack changes about item values.
 *
 * @param items by item id
 * @param tags by item tag id, without the {@code #}; an item listed by id beats its tags
 * @param builtInValues whether the values the mod ships count
 */
public record ValueOverridesEntity(
        Map<String, ValueEntryEntity> items,
        Map<String, ValueEntryEntity> tags,
        boolean builtInValues) {
    /** No changes. */
    public static final ValueOverridesEntity NONE =
            new ValueOverridesEntity(Map.of(), Map.of(), true);

    /** Keeps its own copies. */
    public ValueOverridesEntity {
        items = Map.copyOf(items);
        tags = Map.copyOf(tags);
    }

    /** The rules of every entry that has some, by the key as a pack writes it. */
    public Map<String, List<ValueRuleEntity>> rules() {
        Map<String, List<ValueRuleEntity>> result = new LinkedHashMap<>();
        items.forEach((id, entry) -> put(result, id, entry));
        tags.forEach((tag, entry) -> put(result, "#" + tag, entry));
        return result;
    }

    /** Adds the entry's rules under the key, if it has any. */
    private static void put(
            Map<String, List<ValueRuleEntity>> result, String key, ValueEntryEntity entry) {
        if (!entry.rules().isEmpty()) result.put(key, entry.rules());
    }
}
