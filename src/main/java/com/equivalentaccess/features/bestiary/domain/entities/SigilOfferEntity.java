package com.equivalentaccess.features.bestiary.domain.entities;

import java.util.Map;

/**
 * What the game knows about a creature's sigil and drops.
 *
 * @param price copper for one sigil; 0 when none can be sold
 * @param shares the share of kills that give each drop, by item id
 * @param counts how many of each one kill gives on average
 */
public record SigilOfferEntity(long price, Map<String, Double> shares, Map<String, Double> counts) {
    /** Keeps its own copies of the maps. */
    public SigilOfferEntity {
        shares = Map.copyOf(shares);
        counts = Map.copyOf(counts);
    }
}
