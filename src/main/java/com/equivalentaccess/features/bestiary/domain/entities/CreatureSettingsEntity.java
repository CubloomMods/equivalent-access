package com.equivalentaccess.features.bestiary.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Everything that is true of one creature once every layer has had its say.
 *
 * @param price the pack's fixed price; empty when the price follows the drops
 * @param countedChance the least chance for a drop to count towards the price
 * @param trophy the item only it drops, if it has one
 * @param milestones what further kills earn
 */
public record CreatureSettingsEntity(
        boolean shown,
        boolean sigil,
        Optional<Long> price,
        int pricePercent,
        int kills,
        boolean boss,
        Enums.LootMode loot,
        Optional<Double> portraitScale,
        int profitPercent,
        double countedChance,
        Map<String, Double> keep,
        List<String> codeDrops,
        Optional<String> trophy,
        List<MilestoneEntity> milestones) {
    /** Keeps its own copies of the collections. */
    public CreatureSettingsEntity {
        keep = Map.copyOf(keep);
        codeDrops = List.copyOf(codeDrops);
        milestones = List.copyOf(milestones);
    }
}
