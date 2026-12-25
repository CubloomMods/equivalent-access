package com.equivalentaccess.features.value.domain;

import com.equivalentaccess.shared.money.Copper;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What the mod ships about values.
 *
 * @param values what is dug, gathered or looted
 * @param recipes ways to make items that the game has no recipe to read for
 * @param unobtainable items survival cannot get, so that they are not reported as missing
 */
public record ShippedValues(
        Map<String, Copper> values, List<Recipe> recipes, Set<String> unobtainable) {
    /** Keeps its own copies. */
    public ShippedValues {
        values = Map.copyOf(values);
        recipes = List.copyOf(recipes);
        unobtainable = Set.copyOf(unobtainable);
    }
}
