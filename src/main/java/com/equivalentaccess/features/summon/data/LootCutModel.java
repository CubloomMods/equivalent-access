package com.equivalentaccess.features.summon.data;

import com.equivalentaccess.features.summon.domain.LootCut;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashSet;
import java.util.Set;

/** One element of {@code lootCuts}. */
record LootCutModel(Set<String> entities, Set<String> items, double keep) {
    /** Keeps its own copies of what it is given. */
    public LootCutModel {
        entities = Set.copyOf(entities);
        items = Set.copyOf(items);
    }

    /** Reads one element of the file; a missing required field throws. */
    static LootCutModel fromJson(JsonObject o) {
        double keep = Math.max(0, Math.min(1, o.get("keep").getAsDouble()));
        return new LootCutModel(strings(o, "entities"), strings(o, "items"), keep);
    }

    /** The domain value of what was read. */
    LootCut toEntity() {
        return new LootCut(entities, items, keep);
    }

    private static Set<String> strings(JsonObject o, String key) {
        Set<String> out = new HashSet<>();
        if (o.has(key)) {
            for (JsonElement e : o.getAsJsonArray(key)) out.add(e.getAsString());
        }
        return out;
    }
}
