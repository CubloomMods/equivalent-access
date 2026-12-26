package com.equivalentaccess.features.bestiary.domain;

import com.equivalentaccess.core.constants.Enums;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Everything that is true of one creature once every layer has had its say.
 *
 * @param price the pack's fixed price; empty when the price follows the drops
 * @param trophy the item only it drops, if it has one
 * @param milestones what further kills earn
 */
public record CreatureSettings(
        boolean shown,
        boolean sigil,
        Optional<Long> price,
        int kills,
        boolean boss,
        Enums.LootMode loot,
        Optional<Double> portraitScale,
        int profitPercent,
        Map<String, Double> keep,
        List<String> codeDrops,
        Optional<String> trophy,
        List<Milestone> milestones) {
    /** Keeps its own copies of the collections. */
    public CreatureSettings {
        keep = Map.copyOf(keep);
        codeDrops = List.copyOf(codeDrops);
        milestones = List.copyOf(milestones);
    }
}
