package com.equivalentaccess.features.economy.domain.calculators;

import com.equivalentaccess.core.constants.Enums;
import com.equivalentaccess.features.economy.domain.entities.AmountEntity;
import com.equivalentaccess.features.economy.domain.entities.ItemValueEntity;
import com.equivalentaccess.features.economy.domain.entities.RecipeEntity;
import com.equivalentaccess.features.economy.domain.entities.ShippedValuesEntity;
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
import java.util.TreeMap;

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
        // tags in name order, so that an item in two of them always gets the same value
        Map<String, Long> chosen = new HashMap<>();
        Map<String, String> tagOf = new HashMap<>();
        new TreeMap<>(changes.tags())
                .forEach((tag, entry) ->
                        entry.value()
                                .ifPresent(value ->
                                        game.tagged(tag)
                                                .forEach(id -> {
                                                    chosen.put(id, value);
                                                    tagOf.put(id, tag);
                                                })));
        Map<String, Long> priced = new HashMap<>();
        Map<String, Optional<String>> learns = new HashMap<>();
        changes.items()
                .forEach((id, entry) -> {
                    entry.value().ifPresent(value -> priced.put(id, value));
                    entry.learns().ifPresent(taught -> learns.put(id, taught.item()));
                });
        chosen.putAll(priced);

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

        // whose value each item takes; a pack naming another item beats the shipped entry
        Map<String, String> named = new HashMap<>(shipped.learns());
        Set<String> itself = new HashSet<>();
        learns.forEach((item, other) ->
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

        Map<String, String> copies = new HashMap<>();
        ends(named)
                .forEach((item, base) -> {
                    // naming another item beats a price the tag gives, but not the item's own
                    boolean names =
                            !itself.contains(item)
                                    && learns.getOrDefault(item, Optional.empty()).isPresent();
                    if (priced.containsKey(item) || (chosen.containsKey(item) && !names)) return;
                    copies.put(item, base);
                });

        Map<String, AmountEntity> values =
                ValueSolverCalculator.solve(
                        fixed, removed, copies, recipes(shipped, game), game::leftBehind);

        Map<String, ValueOriginEntity> origins = new HashMap<>();
        removed.forEach(item -> origins.put(item, origin(Enums.ValueOrigin.REMOVED, List.of())));
        values.keySet()
                .forEach(item -> {
                    if (copies.containsKey(item)) {
                        origins.put(
                                item, origin(Enums.ValueOrigin.COPIED, List.of(copies.get(item))));
                    } else if (priced.containsKey(item)) {
                        origins.put(item, origin(Enums.ValueOrigin.PACK_ITEM, List.of()));
                    } else if (chosen.containsKey(item)) {
                        origins.put(
                                item, origin(Enums.ValueOrigin.PACK_TAG, List.of(tagOf.get(item))));
                    } else if (fixed.containsKey(item)) {
                        origins.put(item, origin(Enums.ValueOrigin.BUILT_IN, List.of()));
                    } else {
                        origins.put(item, origin(Enums.ValueOrigin.RECIPE, List.of()));
                    }
                });
        return book(
                values, taught(learns, teaching, ends(teaching)), origins, rules(changes, game));
    }

    /** Each item's own rules, then those of its tags, in the tags' name order. */
    private static Map<String, List<ValueRuleEntity>> rules(
            ValueOverridesEntity changes, GameItemsGateway game) {
        Map<String, List<ValueRuleEntity>> result = new HashMap<>();
        changes.items()
                .forEach((id, entry) -> {
                    if (!entry.rules().isEmpty()) result.put(id, new ArrayList<>(entry.rules()));
                });
        new TreeMap<>(changes.tags())
                .forEach((tag, entry) -> {
                    if (entry.rules().isEmpty()) return;
                    game.tagged(tag)
                            .forEach(item ->
                                    result.computeIfAbsent(item, i -> new ArrayList<>())
                                            .addAll(entry.rules()));
                });
        return result;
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

    /** One origin. */
    private static ValueOriginEntity origin(Enums.ValueOrigin kind, List<String> from) {
        return new ValueOriginEntity(kind, from);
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
            Map<String, Optional<String>> learns,
            Map<String, String> named,
            Map<String, String> standsFor) {
        Set<String> never = new HashSet<>();
        learns.forEach((item, other) -> {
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
