package com.equivalentaccess.features.economy.value.domain.calculators;

import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.entities.RecipeEntity;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

/**
 * Gives made items their value: what the cheapest of their recipes uses up, shared over how many it
 * makes. No recipe then makes something worth more than what went in.
 */
public final class ValueSolverCalculator {
    /**
     * How often all recipes are tried. A chain of recipes is shorter than this; only recipes that
     * make more of an item out of itself would go on forever.
     */
    private static final int PASSES = 64;

    /** Holds functions only: never made. */
    private ValueSolverCalculator() {}

    /**
     * The fixed values together with those of everything that can be made from them.
     *
     * @param fixed values that no recipe changes
     * @param untradable items that get no value from a recipe either
     * @param recipes every recipe, in any order
     * @param leftBehind for an ingredient that hands something back, such as a filled bucket, what
     *     it hands back
     */
    public static Map<String, CopperEntity> solve(
            Map<String, CopperEntity> fixed,
            Set<String> untradable,
            List<RecipeEntity> recipes,
            Function<String, Optional<String>> leftBehind) {
        List<RecipeEntity> ordered =
                recipes.stream()
                        .filter(r -> r.count() > 0)
                        .filter(r -> !fixed.containsKey(r.result()))
                        .filter(r -> !untradable.contains(r.result()))
                        .sorted(
                                Comparator.comparing(RecipeEntity::result)
                                        .thenComparing(r -> r.ingredients().toString()))
                        .toList();
        Map<String, CopperEntity> values = new HashMap<>(fixed);
        boolean changed = true;
        for (int pass = 0; changed && pass < PASSES; pass++) {
            changed = false;
            for (RecipeEntity recipe : ordered) {
                Optional<CopperEntity> cost = cost(recipe, values, leftBehind);
                if (cost.isEmpty() || cost.get().isZero()) continue;
                CopperEntity one = cost.get().dividedBy(recipe.count());
                CopperEntity known = values.get(recipe.result());
                if (known == null || one.compareTo(known) < 0) {
                    values.put(recipe.result(), one);
                    changed = true;
                }
            }
        }
        return Map.copyOf(values);
    }

    /** What the recipe uses up, or empty while one of its ingredients has no value. */
    private static Optional<CopperEntity> cost(
            RecipeEntity recipe,
            Map<String, CopperEntity> values,
            Function<String, Optional<String>> leftBehind) {
        CopperEntity total = CopperEntity.ZERO;
        for (List<String> choices : recipe.ingredients()) {
            Optional<CopperEntity> cheapest =
                    choices.stream()
                            .flatMap(id -> usedUp(id, values, leftBehind).stream())
                            .min(Comparator.naturalOrder());
            if (cheapest.isEmpty()) return Optional.empty();
            total = total.plus(cheapest.get());
        }
        return Optional.of(total);
    }

    /** What using the item costs: its value less that of what it hands back. */
    private static Optional<CopperEntity> usedUp(
            String id,
            Map<String, CopperEntity> values,
            Function<String, Optional<String>> leftBehind) {
        CopperEntity value = values.get(id);
        if (value == null) return Optional.empty();
        Optional<String> back = leftBehind.apply(id);
        if (back.isEmpty()) return Optional.of(value);
        CopperEntity returned = values.get(back.get());
        return returned == null ? Optional.empty() : Optional.of(value.minus(returned));
    }
}
