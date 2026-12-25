package com.equivalentaccess.features.value.domain;

import com.equivalentaccess.shared.money.Copper;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * The value of every item: the mod's own, changed by the pack. Worked out again when the pack's
 * changes or the game's tags and recipes do, and otherwise kept.
 */
public final class ItemValues implements ValueRepository {
    private final Map<String, Copper> defaults;
    private final OverrideRepository overrides;
    private final GameItems game;
    private Map<String, Copper> values = Map.of();
    private ValueOverrides applied = ValueOverrides.NONE;
    private long generation;
    private boolean built;

    /** Starts from {@code defaults} and applies the changes of {@code overrides}. */
    public ItemValues(Map<String, Copper> defaults, OverrideRepository overrides, GameItems game) {
        this.defaults = Map.copyOf(defaults);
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

        Map<String, Copper> result = new HashMap<>(defaults);
        chosen.forEach((id, value) -> {
            if (value > 0) {
                result.put(id, Copper.of(value));
            } else {
                result.remove(id);
            }
        });
        return Map.copyOf(result);
    }
}
