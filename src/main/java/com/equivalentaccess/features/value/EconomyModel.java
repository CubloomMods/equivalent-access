package com.equivalentaccess.features.value;

import com.equivalentaccess.core.constants.ValueConstants;
import com.google.gson.JsonObject;

/** {@code economy.json}. */
public record EconomyModel(int buyPercent, int sellPercent) {
    /** Reads the file, filling in what it leaves out. */
    public static EconomyModel fromJson(JsonObject root) {
        EconomyModel model =
                new EconomyModel(
                        percent(root, "buyPercent", ValueConstants.DEFAULT_BUY_PERCENT),
                        percent(root, "sellPercent", ValueConstants.DEFAULT_SELL_PERCENT));
        model.toEntity(); // rejects a wrong pair here, where a failed read keeps the last good one
        return model;
    }

    private static int percent(JsonObject root, String key, int otherwise) {
        if (!root.has(key)) return otherwise;
        int percent = root.get(key).getAsBigDecimal().intValueExact();
        if (percent > ValueConstants.LARGEST_PERCENT) {
            throw new IllegalArgumentException(key + " is too large: " + percent);
        }
        return percent;
    }

    /** The settings the file defines; a pair that would make money is rejected. */
    public EconomySettings toEntity() {
        return new EconomySettings(buyPercent, sellPercent);
    }
}
