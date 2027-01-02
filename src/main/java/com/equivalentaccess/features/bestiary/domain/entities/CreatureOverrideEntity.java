package com.equivalentaccess.features.bestiary.domain.entities;

import com.equivalentaccess.core.constants.Enums;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * What one layer says about a creature. Whatever it leaves empty is left to the layer below.
 *
 * @param shown whether the Bestiary lists it
 * @param sigil whether its sigil can be had
 * @param price price of one sigil
 * @param kills kills that unlock the sigil
 * @param boss whether it counts as a boss
 * @param loot what a summoned one leaves behind
 * @param portraitScale how large the page draws it, 1 being fitted to the frame
 * @param pricePercent the worked out price in percent, 200 being twice as dear
 * @param profitPercent what farming it earns over the price
 * @param countedChance the least chance for a drop to count towards the price
 * @param keep the chance, 0 to 1, that a summoned one keeps a drop, by item id
 * @param codeDrops items the creature drops from code, which the price counts
 * @param trophy the item only it drops, or {@code none}
 * @param milestones the kill milestones, replacing the shared ones; empty list for none
 */
public record CreatureOverrideEntity(
        Optional<Boolean> shown,
        Optional<Boolean> sigil,
        Optional<Long> price,
        Optional<Integer> pricePercent,
        Optional<Integer> kills,
        Optional<Boolean> boss,
        Optional<Enums.LootMode> loot,
        Optional<Double> portraitScale,
        Optional<Integer> profitPercent,
        Optional<Double> countedChance,
        Map<String, Double> keep,
        Optional<List<String>> codeDrops,
        Optional<String> trophy,
        Optional<List<MilestoneEntity>> milestones) {
    /** A layer that says nothing. */
    public static final CreatureOverrideEntity NOTHING =
            new CreatureOverrideEntity(
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty(),
                    Map.of(),
                    Optional.empty(),
                    Optional.empty(),
                    Optional.empty());

    /** Keeps its own copies of the collections. */
    public CreatureOverrideEntity {
        keep = Map.copyOf(keep);
        codeDrops = codeDrops.map(List::copyOf);
        milestones = milestones.map(List::copyOf);
    }

    /** This layer laid over {@code lower}: what this one says wins, drop by drop for chances. */
    public CreatureOverrideEntity over(CreatureOverrideEntity lower) {
        Map<String, Double> chances = new HashMap<>(lower.keep);
        chances.putAll(keep);
        // one replaces the other, so that the nearer of the two says how the sigil is priced
        boolean priced = price.isPresent() || pricePercent.isPresent();
        return new CreatureOverrideEntity(
                shown.or(() -> lower.shown),
                sigil.or(() -> lower.sigil),
                priced ? price : lower.price,
                priced ? pricePercent : lower.pricePercent,
                kills.or(() -> lower.kills),
                boss.or(() -> lower.boss),
                loot.or(() -> lower.loot),
                portraitScale.or(() -> lower.portraitScale),
                profitPercent.or(() -> lower.profitPercent),
                countedChance.or(() -> lower.countedChance),
                chances,
                codeDrops.or(() -> lower.codeDrops),
                trophy.or(() -> lower.trophy),
                milestones.or(() -> lower.milestones));
    }
}
