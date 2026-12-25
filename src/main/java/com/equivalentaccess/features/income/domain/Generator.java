package com.equivalentaccess.features.income.domain;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

/**
 * A virtual generator, bought with EMC in the Ledger. Each one owned adds {@code incomePerMinute};
 * the price of the next one is baseCost * costGrowth^owned. Defined in
 * config/equivalent_access/generators.json.
 */
public record Generator(
        String id,
        String name,
        String icon,
        long baseCost,
        long incomePerMinute,
        double costGrowth) {
    public static final String SAMPLE =
            """
            {
              "generators": []
            }
            """;

    public long costOfNext(int owned) {
        double cost = Math.ceil(baseCost * Math.pow(costGrowth, owned));
        return (long) Math.min(cost, (double) (Long.MAX_VALUE / 4));
    }

    public static List<Generator> parseAll(JsonObject root) {
        List<Generator> out = new ArrayList<>();
        JsonArray arr =
                root.has("generators") ? root.getAsJsonArray("generators") : new JsonArray();
        for (JsonElement el : arr) {
            JsonObject o = el.getAsJsonObject();
            out.add(
                    new Generator(
                            o.get("id").getAsString(),
                            o.get("name").getAsString(),
                            o.has("icon") ? o.get("icon").getAsString() : "minecraft:gold_ingot",
                            o.get("baseCost").getAsLong(),
                            o.get("incomePerMinute").getAsLong(),
                            o.has("costGrowth") ? o.get("costGrowth").getAsDouble() : 1.15));
        }
        return out;
    }
}
