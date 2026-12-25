package com.equivalentaccess.features.income.domain;

import com.google.gson.JsonObject;

/**
 * config/equivalent_access/income.json. Base income is 0 by default so other packs opt in. Income
 * is stored per MINUTE but paid every {@code intervalTicks} game ticks (20 = once a second, 10 =
 * twice a second), with the fraction carried over so nothing is lost to rounding. The old key
 * "intervalSeconds" is still read.
 */
public record IncomeSettings(long baseEmcPerMinute, int intervalTicks) {
    public static final String SAMPLE =
            """
            {
              "baseEmcPerMinute": 0,
              "intervalTicks": 20
            }
            """;

    public static IncomeSettings parse(JsonObject root) {
        long base = root.has("baseEmcPerMinute") ? root.get("baseEmcPerMinute").getAsLong() : 0L;
        int ticks =
                root.has("intervalTicks")
                        ? root.get("intervalTicks").getAsInt()
                        : root.has("intervalSeconds")
                                ? root.get("intervalSeconds").getAsInt() * 20
                                : 20;
        return new IncomeSettings(Math.max(0, base), Math.max(1, ticks));
    }
}
