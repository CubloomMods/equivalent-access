package com.equivalentaccess.features.economy.domain.services;

import com.equivalentaccess.features.economy.domain.calculators.ValueSolverCalculator;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.features.economy.domain.gateways.GameItemsGateway;
import com.equivalentaccess.features.economy.domain.repositories.OverrideRepository;
import com.equivalentaccess.features.economy.domain.repositories.ValueRepository;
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
    private Map<String, AmountEntity> values = Map.of();

    /** What the sale of each item that is not simply itself teaches. */
    private Map<String, Optional<String>> taught = Map.of();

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
    public synchronized Map<String, AmountEntity> all() {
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

    /** What a sale of each item that is not simply itself teaches. */
    @Override
    public synchronized Map<String, Optional<String>> learns() {
        all();
        return taught;
    }

    /** Works out every value: shipped, changed by the pack, then priced from recipes. */
    private void build(ValueOverridesEntity changes) {
        // tags in name order, so that an item in two of them always gets the same value
        Map<String, Long> chosen = new HashMap<>();
        new TreeMap<>(changes.tags())
                .forEach((tag, value) -> game.tagged(tag).forEach(id -> chosen.put(id, value)));
        chosen.putAll(changes.items());

        Map<String, AmountEntity> fixed =
                new HashMap<>(changes.builtInValues() ? shipped.values() : Map.of());
        Set<String> removed = new HashSet<>();
        chosen.forEach((id, value) -> {
            if (value > 0) {
                fixed.put(id, AmountEntity.of(value));
            } else {
                fixed.remove(id);
                removed.add(id);
            }
        });
        List<RecipeEntity> recipes = new ArrayList<>(game.recipes());
        shipped.follows()
                .forEach((item, other) ->
                        recipes.add(new RecipeEntity(item, 1, List.of(List.of(other)))));
        Map<String, AmountEntity> solved =
                new HashMap<>(
                        ValueSolverCalculator.solve(fixed, removed, recipes, game::leftBehind));

        // whose value each item takes; a pack naming another item beats the shipped entry
        Map<String, String> named = new HashMap<>(shipped.sellsAs());
        Set<String> itself = new HashSet<>();
        changes.learns()
                .forEach((item, other) ->
                        other.ifPresent(o -> {
                            if (o.equals(item)) {
                                itself.add(item);
                            } else {
                                named.put(item, o);
                            }
                        }));
        // naming itself only changes what is taught, so the value still comes from the same place
        Map<String, String> teaching = new HashMap<>(named);
        teaching.keySet().removeAll(itself);
        taught = taught(changes, teaching, ends(teaching));
        // a stand-in is worth what that item is, unless the pack priced it itself
        ends(named)
                .forEach((item, base) -> {
                    // naming another item beats a price the tag gives, but not the item's own
                    boolean names =
                            !itself.contains(item)
                                    && changes.learns()
                                            .getOrDefault(item, Optional.empty())
                                            .isPresent();
                    if (changes.items().containsKey(item) || (chosen.containsKey(item) && !names))
                        return;
                    Optional.ofNullable(solved.get(base))
                            .ifPresentOrElse(
                                    value -> solved.put(item, value), () -> solved.remove(item));
                });
        values = Map.copyOf(solved);
    }

    /** Where each stand-in leads, followed to the end. */
    private static Map<String, String> ends(Map<String, String> named) {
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
        return result;
    }

    /** What each sale teaches: the end it stands for, or nothing when it leads to "never". */
    private static Map<String, Optional<String>> taught(
            ValueOverridesEntity changes,
            Map<String, String> named,
            Map<String, String> standsFor) {
        Set<String> never = new HashSet<>();
        changes.learns()
                .forEach((item, other) -> {
                    if (other.isEmpty()) never.add(item);
                });
        Map<String, Optional<String>> result = new HashMap<>();
        standsFor.forEach((item, base) -> result.put(item, Optional.of(base)));
        Set<String> all = new HashSet<>(named.keySet());
        all.addAll(never);
        for (String item : all) {
            Set<String> seen = new HashSet<>();
            for (String at = item; at != null && seen.add(at); at = named.get(at)) {
                if (never.contains(at)) result.put(item, Optional.empty());
            }
        }
        return Map.copyOf(result);
    }
}
