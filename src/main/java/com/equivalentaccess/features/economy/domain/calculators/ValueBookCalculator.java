package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.PackPricesEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.StandInsEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueBookEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOriginEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueRuleEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The rules of value, in one place: the mod's own, changed by the pack, copied to stand-ins and
 * then followed through recipes.
 */
public final class ValueBookCalculator {
    /** Holds functions only: never made. */
    private ValueBookCalculator() {}

    /** Every value, what each sale teaches and where each value comes from. */
    public static ValueBookEntity calculate(
            ShippedValuesEntity shipped, ValueOverridesEntity changes, GameItemsGateway game) {
        PackPricesEntity pack = PackPricesCalculator.calculate(changes, game);
        Map<String, AmountEntity> fixed =
                new HashMap<>(changes.builtInValues() ? shipped.values() : Map.of());
        Set<String> removed = new HashSet<>();
        pack.prices()
                .forEach((id, value) -> {
                    if (value > 0) {
                        fixed.put(id, AmountEntity.of(value));
                    } else {
                        fixed.remove(id);
                        removed.add(id);
                    }
                });
        StandInsEntity standIns = StandInsCalculator.calculate(shipped.learns(), changes, pack);
        Map<String, AmountEntity> values =
                ValueSolverCalculator.solve(
                        fixed,
                        removed,
                        standIns.copies(),
                        recipes(shipped, game),
                        game::leftBehind);
        return book(
                values,
                standIns.taught(),
                ValueOriginsCalculator.calculate(
                        values.keySet(), fixed.keySet(), standIns.copies(), pack),
                ItemRulesCalculator.calculate(changes, game));
    }

    /** One record for each item anything says something about. */
    private static ValueBookEntity book(
            Map<String, AmountEntity> values,
            Map<String, Optional<String>> taught,
            Map<String, ValueOriginEntity> origins,
            Map<String, List<ValueRuleEntity>> rules) {
        Set<String> ids = new HashSet<>(values.keySet());
        ids.addAll(taught.keySet());
        ids.addAll(origins.keySet());
        ids.addAll(rules.keySet());
        Map<String, ItemValueEntity> items = new HashMap<>();
        for (String id : ids) {
            items.put(
                    id,
                    new ItemValueEntity(
                            Optional.ofNullable(values.get(id)),
                            taught.getOrDefault(id, Optional.of(id)),
                            Optional.ofNullable(origins.get(id)),
                            rules.getOrDefault(id, List.of())));
        }
        return new ValueBookEntity(items);
    }

    /** The game's recipes and the items the mod says follow another. */
    public static List<RecipeEntity> recipes(ShippedValuesEntity shipped, GameItemsGateway game) {
        List<RecipeEntity> recipes = new ArrayList<>(game.recipes());
        shipped.follows()
                .forEach((item, other) ->
                        recipes.add(new RecipeEntity(item, 1, List.of(List.of(other)))));
        return recipes;
    }
}
