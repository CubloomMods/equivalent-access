package com.equivalentaccess.features.summon.domain;

import java.util.Set;

/**
 * A chance that a drop survives. {@code keep} (0 to 1) applies to drops of {@code items} (all items
 * when empty) from {@code entities}.
 */
public record LootCut(Set<String> entities, Set<String> items, double keep) {
    /** Keeps its own copies of the sets. */
    public LootCut {
        entities = Set.copyOf(entities);
        items = Set.copyOf(items);
    }

    /** True for a listed creature and, when items are listed, a listed item. */
    boolean applies(String entityId, String itemId) {
        return entities.contains(entityId) && (items.isEmpty() || items.contains(itemId));
    }
}
