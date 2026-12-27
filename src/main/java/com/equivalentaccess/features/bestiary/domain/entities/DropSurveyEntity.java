package com.equivalentaccess.features.bestiary.domain.entities;

import java.util.Map;

/**
 * What a creature's loot gives, learned by rolling it many times without Looting.
 *
 * @param counts how many of each item one kill gives on average, by item id
 * @param shares the share of kills that give the item at all, by item id
 */
public record DropSurveyEntity(Map<String, Double> counts, Map<String, Double> shares) {
    /** A creature that drops nothing. */
    public static final DropSurveyEntity NOTHING = new DropSurveyEntity(Map.of(), Map.of());

    /** Keeps its own copies of the maps. */
    public DropSurveyEntity {
        counts = Map.copyOf(counts);
        shares = Map.copyOf(shares);
    }
}
