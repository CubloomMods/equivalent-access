package com.equivalentaccess.features.bestiary.domain;

import com.equivalentaccess.core.constants.BestiaryConstants;
import com.equivalentaccess.core.constants.Enums;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The drop slots of a page: the likeliest first, and unseen items as unknown. */
public final class DropLines {
    private DropLines() {}

    /**
     * One line for each drop the survey knows, then one for each seen item it does not know, such
     * as gear the creature carried.
     *
     * @param shares the share of kills that give each surveyed item
     * @param seen what the player has seen it drop
     */
    public static List<DropLine> of(Map<String, Double> shares, List<String> seen) {
        List<DropLine> lines = new ArrayList<>();
        shares.entrySet().stream()
                .sorted(
                        Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder())
                                .thenComparing(Map.Entry.comparingByKey()))
                .forEach(e ->
                        lines.add(
                                new DropLine(
                                        Optional.of(e.getKey()).filter(seen::contains),
                                        rarity(e.getValue()))));
        seen.stream()
                .filter(item -> !shares.containsKey(item))
                .forEach(item -> lines.add(new DropLine(Optional.of(item), Enums.DropRarity.RARE)));
        return lines;
    }

    private static Enums.DropRarity rarity(double share) {
        if (share >= BestiaryConstants.COMMON_SHARE) return Enums.DropRarity.COMMON;
        return share >= BestiaryConstants.UNCOMMON_SHARE
                ? Enums.DropRarity.UNCOMMON
                : Enums.DropRarity.RARE;
    }
}
