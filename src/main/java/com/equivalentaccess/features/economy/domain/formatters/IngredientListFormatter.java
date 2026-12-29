package com.equivalentaccess.features.economy.domain.formatters;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** A recipe's ingredients as one line, each named once with how many there are. */
public final class IngredientListFormatter {
    /** Holds functions only: never made. */
    private IngredientListFormatter() {}

    /** Such as {@code 2 x a:plank, a:nail}, in the order first used. */
    public static String counted(List<String> ingredients) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        ingredients.forEach(item -> counts.merge(item, 1, Integer::sum));
        return counts.entrySet().stream()
                .map(e -> e.getValue() == 1 ? e.getKey() : e.getValue() + " x " + e.getKey())
                .collect(Collectors.joining(", "));
    }
}
