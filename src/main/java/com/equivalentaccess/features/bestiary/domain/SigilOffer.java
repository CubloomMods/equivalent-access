package com.equivalentaccess.features.bestiary.domain;

import java.util.Map;

/**
 * What the game knows about a creature's sigil and drops.
 *
 * @param price copper for one sigil; 0 when none can be sold
 * @param shares the share of kills that give each drop, by item id
 * @param counts how many of each one kill gives on average
 * @param values copper selling one of each pays, for those that have a value
 */
public record SigilOffer(
        long price,
        Map<String, Double> shares,
        Map<String, Double> counts,
        Map<String, Long> values) {
    /** Keeps its own copies of the maps. */
    public SigilOffer {
        shares = Map.copyOf(shares);
        counts = Map.copyOf(counts);
        values = Map.copyOf(values);
    }
}
