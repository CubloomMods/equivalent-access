package com.equivalentaccess.features.value.data;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.core.constants.ValueConstants;
import com.equivalentaccess.features.value.domain.EconomySettings;
import com.google.gson.JsonObject;

/** {@code economy.json}. */
public record EconomyModel(int buyPercent, int sellPercent) {
    /** Reads the file, filling in what it leaves out. */
    public static EconomyModel fromJson(JsonObject root) {
        EconomyModel model =
                new EconomyModel(
                        percent(root, "buyPercent", ValueConstants.DEFAULT_BUY_PERCENT),
                        percent(root, "sellPercent", ValueConstants.DEFAULT_SELL_PERCENT));
        if (model.toEntity().sellsAboveBuying()) { // toEntity rejects a wrong number here
            ModConstants.LOG.warn("economy.json sells above buying: trading back and forth earns");
        }
        return model;
    }

    /** A whole percentage, or the default when absent. */
    private static int percent(JsonObject root, String key, int otherwise) {
        if (!root.has(key)) return otherwise;
        int percent = root.get(key).getAsBigDecimal().intValueExact();
        if (percent > ValueConstants.LARGEST_PERCENT) {
            throw new IllegalArgumentException(key + " is too large: " + percent);
        }
        return percent;
    }

    /** The settings the file defines; a number out of range is rejected. */
    public EconomySettings toEntity() {
        return new EconomySettings(buyPercent, sellPercent);
    }
}
