package com.equivalentaccess.summon;

import com.google.gson.JsonObject;

import java.util.HashSet;
import java.util.Set;

/** config/equivalent_access/summon.json. Only entity ids on the whitelist can be summoned. Empty by default. */
public record SummonSettings(Set<String> allowed) {
    public static final String SAMPLE = """
            {
              "allowed": []
            }
            """;

    public static SummonSettings parse(JsonObject root) {
        Set<String> ids = new HashSet<>();
        if (root.has("allowed")) root.getAsJsonArray("allowed").forEach(e -> ids.add(e.getAsString()));
        return new SummonSettings(ids);
    }
}
