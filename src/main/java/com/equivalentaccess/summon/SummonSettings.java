package com.equivalentaccess.summon;

import com.google.gson.JsonObject;

import java.util.HashSet;
import java.util.Set;

/**
 * config/equivalent_access/summon.json. Only entity ids on the whitelist can be summoned. Empty by default. With "noLoot" true, what a
 * sigil summoned drops nothing (items and experience), so summoning is a way to fight, never a way to farm.
 */
public record SummonSettings(Set<String> allowed, boolean noLoot) {
    public static final String SAMPLE = """
            {
              "allowed": [],
              "noLoot": false
            }
            """;

    public static SummonSettings parse(JsonObject root) {
        Set<String> ids = new HashSet<>();
        if (root.has("allowed")) root.getAsJsonArray("allowed").forEach(e -> ids.add(e.getAsString()));
        return new SummonSettings(ids, root.has("noLoot") && root.get("noLoot").getAsBoolean());
    }

    /** Whether a creature that dies should drop nothing: it was summoned by a sigil and the config says summons drop nothing. */
    public boolean suppressesLoot(boolean summoned) {
        return noLoot && summoned;
    }
}
