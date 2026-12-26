package com.equivalentaccess.features.bestiary.domain;

import java.util.Map;

/**
 * What the game knows about a creature's sigil and drops.
 *
 * @param price copper for one sigil; 0 when none can be sold
 * @param shares the share of kills that give each drop, by item id
 */
public record SigilOffer(long price, Map<String, Double> shares) {
    /** Keeps its own copy of the shares. */
    public SigilOffer {
        shares = Map.copyOf(shares);
    }
}
