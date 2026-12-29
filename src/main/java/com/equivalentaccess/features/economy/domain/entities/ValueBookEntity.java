package com.equivalentaccess.features.economy.domain.entities;

import java.util.Map;

/**
 * Everything the value rules worked out.
 *
 * @param items by item id; an item the values say nothing about is absent
 */
public record ValueBookEntity(Map<String, ItemValueEntity> items) {
    /** Keeps its own copy. */
    public ValueBookEntity {
        items = Map.copyOf(items);
    }

    /** Nothing about any item. */
    public static final ValueBookEntity EMPTY = new ValueBookEntity(Map.of());
}
