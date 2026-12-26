package com.equivalentaccess.features.economy.value.domain.services;

import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.calculators.ValueSolverCalculator;
import com.equivalentaccess.features.economy.value.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.value.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.value.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.value.domain.gateways.GameItemsGateway;
import com.equivalentaccess.features.economy.value.domain.repositories.OverrideRepository;
import com.equivalentaccess.features.economy.value.domain.repositories.ValueRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

/**
 * The value of every item: the mod's own, changed by the pack, and those that follow from recipes.
 * Worked out again when the pack's changes or the game's tags and recipes do, and otherwise kept.
 */
public final class ItemValuesService implements ValueRepository {
    /** The values the mod ships. */
    private final ShippedValuesEntity shipped;

    /** The pack's changes. */
    private final OverrideRepository overrides;

    /** The game's items, tags and recipes. */
    private final GameItemsGateway game;

    /** Every item's value, as last built. */
    private Map<String, CopperEntity> values = Map.of();

    /** Which item each stand-in trades as. */
    private Map<String, String> traded = Map.of();

    /** The changes the values were built with. */
    private ValueOverridesEntity applied = ValueOverridesEntity.NONE;

    /** The game data generation they were built from. */
    private long generation;

    /** Whether they were built at all. */
    private boolean built;

    /** Starts from {@code shipped} and applies the changes of {@code overrides}. */
    public ItemValuesService(
            ShippedValuesEntity shipped, OverrideRepository overrides, GameItemsGateway game) {
        this.shipped = shipped;
        this.overrides = overrides;
        this.game = game;
    }

    /** Every item's value, rebuilt after a change. */
    @Override
    public synchronized Map<String, CopperEntity> all() {
        ValueOverridesEntity current = overrides.get();
        long loaded = game.generation();
        if (!built || !current.equals(applied) || loaded != generation) {
            build(current);
            applied = current;
            generation = loaded;
            built = true;
        }
        return values;
    }

    /** Which item each stand-in trades as. */
    @Override
    public synchronized Map<String, String> sellsAs() {
        all();
        return traded;
    }

    /** Works out every value: shipped, changed by the pack, then priced from recipes. */
    private void build(ValueOverridesEntity changes) {
        // tags in name order, so that an item in two of them always gets the same value
        Map<String, Long> chosen = new HashMap<>();
        new TreeMap<>(changes.tags())
                .forEach((tag, value) -> game.tagged(tag).forEach(id -> chosen.put(id, value)));
        chosen.putAll(changes.items());

        Map<String, CopperEntity> fixed = new HashMap<>(shipped.values());
        Set<String> removed = new HashSet<>();
        chosen.forEach((id, value) -> {
            if (value > 0) {
                fixed.put(id, CopperEntity.of(value));
            } else {
                fixed.remove(id);
                removed.add(id);
            }
        });
        List<RecipeEntity> recipes = new ArrayList<>(game.recipes());
        shipped.follows()
                .forEach((item, other) ->
                        recipes.add(new RecipeEntity(item, 1, List.of(List.of(other)))));
        Map<String, CopperEntity> solved =
                new HashMap<>(
                        ValueSolverCalculator.solve(fixed, removed, recipes, game::leftBehind));

        traded = traded(changes);
        // what sells as another item is worth what that is, unless the pack priced it itself
        traded.forEach((item, base) -> {
            // the item's own sells_as entry beats a price its tag gives it
            if (chosen.containsKey(item) && !changes.sellsAs().containsKey(item)) return;
            Optional.ofNullable(solved.get(base))
                    .ifPresentOrElse(value -> solved.put(item, value), () -> solved.remove(item));
        });
        values = Map.copyOf(solved);
    }

    /** Who trades as whom, each followed to the end; a pack's entry beats the shipped one. */
    private Map<String, String> traded(ValueOverridesEntity changes) {
        Map<String, String> named = new HashMap<>(shipped.sellsAs());
        named.putAll(changes.sellsAs());
        Map<String, String> result = new HashMap<>();
        named.keySet()
                .forEach(item -> {
                    Set<String> seen = new HashSet<>();
                    String last = item;
                    while (named.containsKey(last) && seen.add(last)) {
                        last = named.get(last);
                    }
                    // entries that lead round in a circle are ignored
                    if (!seen.contains(last)) result.put(item, last);
                });
        return Map.copyOf(result);
    }
}
