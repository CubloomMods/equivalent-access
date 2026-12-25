package com.equivalentaccess.features.summon.domain;

import java.util.List;
import java.util.Set;

/**
 * What may be summoned and what a summoned creature drops. Only listed ids can be summoned.
 *
 * @param noLoot summoned creatures drop nothing at all
 * @param lootCuts thins out single drops when they are not switched off entirely
 */
public record SummonSettings(Set<String> allowed, boolean noLoot, List<LootCut> lootCuts) {
    /** Keeps its own copies of the collections. */
    public SummonSettings {
        allowed = Set.copyOf(allowed);
        lootCuts = List.copyOf(lootCuts);
    }

    /** Whether a creature that dies should drop nothing. */
    public boolean suppressesLoot(boolean summoned) {
        return noLoot && summoned;
    }

    /** The chance that one drop is kept; cuts of the same creature and item multiply. */
    public double keepChance(String entityId, String itemId) {
        double keep = 1;
        for (LootCut cut : lootCuts) {
            if (cut.applies(entityId, itemId)) keep *= cut.keep();
        }
        return keep;
    }
}
