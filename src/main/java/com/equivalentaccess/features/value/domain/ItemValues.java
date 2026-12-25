package com.equivalentaccess.features.value.domain;

import com.equivalentaccess.core.constants.TradeConstants;
import com.equivalentaccess.shared.money.Copper;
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
public final class ItemValues implements ValueRepository {
    private final ShippedValues shipped;
    private final OverrideRepository overrides;
    private final GameItems game;
    private Map<String, Copper> values = Map.of();
    private ValueOverrides applied = ValueOverrides.NONE;
    private long generation;
    private boolean built;

    /** Starts from {@code shipped} and applies the changes of {@code overrides}. */
    public ItemValues(ShippedValues shipped, OverrideRepository overrides, GameItems game) {
        this.shipped = shipped;
        this.overrides = overrides;
        this.game = game;
    }

    @Override
    public synchronized Map<String, Copper> all() {
        ValueOverrides current = overrides.get();
        long loaded = game.generation();
        if (!built || !current.equals(applied) || loaded != generation) {
            values = build(current);
            applied = current;
            generation = loaded;
            built = true;
        }
        return values;
    }

    private Map<String, Copper> build(ValueOverrides changes) {
        // tags in name order, so that an item in two of them always gets the same value
        Map<String, Long> chosen = new HashMap<>();
        new TreeMap<>(changes.tags())
                .forEach((tag, value) -> game.tagged(tag).forEach(id -> chosen.put(id, value)));
        chosen.putAll(changes.items());

        Map<String, Copper> fixed = new HashMap<>(shipped.values());
        Set<String> removed = new HashSet<>();
        chosen.forEach((id, value) -> {
            if (value > 0) {
                fixed.put(id, Copper.of(value));
            } else {
                fixed.remove(id);
                removed.add(id);
            }
        });
        List<Recipe> recipes = new ArrayList<>(shipped.recipes());
        recipes.addAll(game.recipes());
        Map<String, Copper> solved =
                new HashMap<>(ValueSolver.solve(fixed, removed, recipes, game::leftBehind));
        // a variant is worth what its base is, unless the pack has its own word on it
        TradeConstants.TRADED_AS.forEach((variant, base) -> {
            if (fixed.containsKey(variant) || removed.contains(variant)) return;
            Optional.ofNullable(solved.get(base))
                    .ifPresentOrElse(
                            value -> solved.put(variant, value), () -> solved.remove(variant));
        });
        return Map.copyOf(solved);
    }
}
