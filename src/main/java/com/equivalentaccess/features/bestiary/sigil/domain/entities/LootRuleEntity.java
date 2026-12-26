package com.equivalentaccess.features.bestiary.sigil.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.Map;

/**
 * What a summoned creature of one kind leaves behind.
 *
 * @param keep the chance, 0 to 1, that a drop survives, by item id; other items always do
 */
public record LootRuleEntity(Enums.LootMode mode, Map<String, Double> keep) {
    /** Keeps its own copy of the chances. */
    public LootRuleEntity {
        keep = Map.copyOf(keep);
    }

    /**
     * Whether one drop stays, for a roll from 0 to 1. What the creature carried always does; the
     * settings only reach what its death made.
     */
    public boolean keeps(boolean carried, String itemId, double roll) {
        return carried || roll < keepChance(itemId);
    }

    /** The chance that one drop of this item is kept. */
    public double keepChance(String itemId) {
        return mode == Enums.LootMode.NONE ? 0 : keep.getOrDefault(itemId, 1.0);
    }
}
