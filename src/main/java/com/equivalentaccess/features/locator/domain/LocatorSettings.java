package com.equivalentaccess.features.locator.domain;

import com.google.gson.JsonObject;

/** config/equivalent_access/locator.json. emcCost is charged per successful search (0 = free). */
public record LocatorSettings(long emcCost, int searchRadiusChunks) {
    public static final String SAMPLE =
            """
            {
              "emcCost": 0,
              "searchRadiusChunks": 100
            }
            """;

    public static LocatorSettings parse(JsonObject root) {
        long cost = root.has("emcCost") ? Math.max(0, root.get("emcCost").getAsLong()) : 0;
        int radius =
                root.has("searchRadiusChunks")
                        ? Math.max(1, root.get("searchRadiusChunks").getAsInt())
                        : 100;
        return new LocatorSettings(cost, radius);
    }
}
