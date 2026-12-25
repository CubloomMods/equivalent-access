package com.equivalentaccess.features.summon.domain;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * config/equivalent_access/summon.json. Only entity ids on the whitelist can be summoned. Empty by
 * default. With "noLoot" true, what a sigil summoned drops nothing (items and experience), so
 * summoning is a way to fight, never a way to farm. Short of that, "lootCuts" thin out single drops
 * of a summoned creature: each cut names creatures, the items it applies to (none named = every
 * item) and the chance `keep` (0 to 1) that such a drop survives. Cuts of the same creature and
 * item multiply. Nothing else changes what a summon drops.
 */
public record SummonSettings(Set<String> allowed, boolean noLoot, List<LootCut> lootCuts) {
    public static final String SAMPLE =
            """
            {
              "allowed": [],
              "noLoot": false,
              "lootCuts": []
            }
            """;

    /**
     * `keep` is the chance that a drop of one of `items` (all items when empty) from one of
     * `entities` survives.
     */
    public record LootCut(Set<String> entities, Set<String> items, double keep) {
        boolean applies(String entityId, String itemId) {
            return entities.contains(entityId) && (items.isEmpty() || items.contains(itemId));
        }
    }

    public SummonSettings(Set<String> allowed, boolean noLoot) {
        this(allowed, noLoot, List.of());
    }

    public static SummonSettings parse(JsonObject root) {
        Set<String> ids = new HashSet<>();
        if (root.has("allowed"))
            root.getAsJsonArray("allowed").forEach(e -> ids.add(e.getAsString()));
        List<LootCut> cuts = new ArrayList<>();
        if (root.has("lootCuts")) {
            for (JsonElement e : root.getAsJsonArray("lootCuts")) {
                JsonObject cut = e.getAsJsonObject();
                double keep = Math.max(0, Math.min(1, cut.get("keep").getAsDouble()));
                cuts.add(new LootCut(strings(cut, "entities"), strings(cut, "items"), keep));
            }
        }
        return new SummonSettings(
                ids, root.has("noLoot") && root.get("noLoot").getAsBoolean(), List.copyOf(cuts));
    }

    private static Set<String> strings(JsonObject o, String key) {
        Set<String> out = new HashSet<>();
        if (o.has(key)) for (JsonElement e : o.getAsJsonArray(key)) out.add(e.getAsString());
        return out;
    }

    /**
     * Whether a creature that dies should drop nothing: it was summoned by a sigil and the config
     * says summons drop nothing.
     */
    public boolean suppressesLoot(boolean summoned) {
        return noLoot && summoned;
    }

    /** The chance (0 to 1) that one drop of `itemId` from a summoned `entityId` is kept. */
    public double keepChance(String entityId, String itemId) {
        double keep = 1;
        for (LootCut cut : lootCuts) if (cut.applies(entityId, itemId)) keep *= cut.keep();
        return keep;
    }
}
