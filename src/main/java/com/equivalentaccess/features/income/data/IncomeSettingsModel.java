package com.equivalentaccess.features.income.data;

import com.equivalentaccess.core.constants.IncomeConstants;
import com.equivalentaccess.features.income.domain.IncomeSettings;
import com.google.gson.JsonObject;

/** {@code income.json}. The old key {@code intervalSeconds} is still read. */
public record IncomeSettingsModel(long baseCoinsPerMinute, int intervalTicks) {
    /** Reads the file, filling in what it leaves out. */
    public static IncomeSettingsModel fromJson(JsonObject root) {
        long base =
                root.has("baseCoinsPerMinute") ? root.get("baseCoinsPerMinute").getAsLong() : 0L;
        int ticks = IncomeConstants.DEFAULT_INTERVAL_TICKS;
        if (root.has("intervalTicks")) {
            ticks = root.get("intervalTicks").getAsInt();
        } else if (root.has("intervalSeconds")) {
            ticks = root.get("intervalSeconds").getAsInt() * 20;
        }
        return new IncomeSettingsModel(Math.max(0, base), Math.max(1, ticks));
    }

    /** The settings the file defines. */
    public IncomeSettings toEntity() {
        return new IncomeSettings(baseCoinsPerMinute, intervalTicks);
    }
}
