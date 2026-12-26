package com.equivalentaccess.features.summon.domain;

import com.equivalentaccess.core.constants.Enums;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * What a summoned creature of one kind leaves behind.
 *
 * @param keep the chance, 0 to 1, that a drop survives, by item id; other items always do
 * @param priced the items the sigil's price counted; empty when that is not known
 */
public record LootRule(
        Enums.LootMode mode, Map<String, Double> keep, Optional<Set<String>> priced) {
    /** Keeps its own copy of the chances. */
    public LootRule {
        keep = Map.copyOf(keep);
        priced = priced.map(Set::copyOf);
    }

    /**
     * Whether a drop may appear at all: one the price counted, or one the creature's own loot can
     * give, such as the wool of its colour.
     */
    public boolean counts(String itemId, Set<String> ownLoot) {
        return priced.map(items -> items.contains(itemId) || ownLoot.contains(itemId)).orElse(true);
    }

    /** The chance that one drop of this item is kept. */
    public double keepChance(String itemId) {
        return mode == Enums.LootMode.NONE ? 0 : keep.getOrDefault(itemId, 1.0);
    }
}
