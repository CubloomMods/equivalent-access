package com.equivalentaccess.features.economy.domain.entities;

import java.util.Map;
import java.util.Optional;

/**
 * Everything the value rules worked out.
 *
 * @param values by item id; an item without a value is absent
 * @param learns what the sale of each item that is not simply itself teaches, empty for nothing
 * @param origins where each value comes from, and which items were set to 0
 */
public record ValueBookEntity(
        Map<String, AmountEntity> values,
        Map<String, Optional<String>> learns,
        Map<String, ValueOriginEntity> origins) {
    /** Keeps its own copies. */
    public ValueBookEntity {
        values = Map.copyOf(values);
        learns = Map.copyOf(learns);
        origins = Map.copyOf(origins);
    }

    /** No values at all. */
    public static final ValueBookEntity EMPTY = new ValueBookEntity(Map.of(), Map.of(), Map.of());
}
