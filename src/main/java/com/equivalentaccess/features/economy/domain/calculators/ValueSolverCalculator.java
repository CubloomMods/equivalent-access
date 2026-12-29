package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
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
     * The fixed values, those copied to stand-ins and those that follow from recipes. An item in
     * {@code copies} is worth what its base is, also when recipes are made from it.
     */
    public static Map<String, AmountEntity> solve(
            Map<String, AmountEntity> fixed,
            Set<String> untradable,
            Map<String, String> copies,
            List<RecipeEntity> recipes,
            Function<String, Optional<String>> leftBehind) {
        List<RecipeEntity> ordered =
                recipes.stream()
                        .filter(r -> r.count() > 0)
                        .filter(r -> !fixed.containsKey(r.result()))
                        .filter(r -> !untradable.contains(r.result()))
                        .filter(r -> !copies.containsKey(r.result()))
                        .sorted(
                                Comparator.comparing(RecipeEntity::result)
                                        .thenComparing(r -> r.ingredients().toString()))
                        .toList();
        Map<String, AmountEntity> values = new HashMap<>(fixed);
        values.keySet().removeAll(copies.keySet());
        boolean changed = true;
        for (int pass = 0; changed && pass < PASSES; pass++) {
            changed = false;
            for (RecipeEntity recipe : ordered) {
                Optional<AmountEntity> cost = cost(recipe, values, leftBehind);
                if (cost.isEmpty() || cost.get().isZero()) continue;
                AmountEntity one = cost.get().dividedBy(recipe.count());
                AmountEntity known = values.get(recipe.result());
                if (known == null || one.compareTo(known) < 0) {
                    values.put(recipe.result(), one);
                    changed = true;
                }
            }
            for (Map.Entry<String, String> copy : copies.entrySet()) {
                AmountEntity base = values.get(copy.getValue());
                if (base != null && !base.equals(values.put(copy.getKey(), base))) changed = true;
            }
        }
        return Map.copyOf(values);
    }

    /** What the recipe that set the item's value uses up; empty when none did. */
    public static List<String> madeFrom(
            String item,
            Map<String, AmountEntity> values,
            List<RecipeEntity> recipes,
            Function<String, Optional<String>> leftBehind) {
        return recipes.stream()
                .filter(r -> r.count() > 0 && r.result().equals(item))
                .filter(r ->
                        cost(r, values, leftBehind)
                                .map(total -> total.dividedBy(r.count()))
                                .equals(Optional.ofNullable(values.get(item))))
                .sorted(Comparator.comparing((RecipeEntity r) -> r.ingredients().toString()))
                .findFirst()
                .map(r ->
                        r.ingredients().stream()
                                .map(choices ->
                                        choices.stream()
                                                .filter(id ->
                                                        usedUp(id, values, leftBehind).isPresent())
                                                .min(
                                                        Comparator.comparing((String id) ->
                                                                usedUp(id, values, leftBehind)
                                                                        .orElseThrow()))
                                                .orElseThrow())
                                .toList())
                .orElse(List.of());
    }

    /** What the recipe uses up, or empty while one of its ingredients has no value. */
    private static Optional<AmountEntity> cost(
            RecipeEntity recipe,
            Map<String, AmountEntity> values,
            Function<String, Optional<String>> leftBehind) {
        AmountEntity total = AmountEntity.ZERO;
        for (List<String> choices : recipe.ingredients()) {
            Optional<AmountEntity> cheapest =
                    choices.stream()
                            .flatMap(id -> usedUp(id, values, leftBehind).stream())
                            .min(Comparator.naturalOrder());
            if (cheapest.isEmpty()) return Optional.empty();
            total = total.plus(cheapest.get());
        }
        return Optional.of(total);
    }

    /** What using the item costs: its value less that of what it hands back. */
    private static Optional<AmountEntity> usedUp(
            String id,
            Map<String, AmountEntity> values,
            Function<String, Optional<String>> leftBehind) {
        AmountEntity value = values.get(id);
        if (value == null) return Optional.empty();
        Optional<String> back = leftBehind.apply(id);
        if (back.isEmpty()) return Optional.of(value);
        AmountEntity returned = values.get(back.get());
        return returned == null ? Optional.empty() : Optional.of(value.minus(returned));
    }
}
