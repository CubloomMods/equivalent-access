package com.equivalentaccess.features.economy.value.data;

import com.equivalentaccess.features.economy.money.domain.Copper;
import com.equivalentaccess.features.economy.value.domain.ShippedValues;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The file the mod ships: an object {@code values} of item id to whole copper, to the id of the
 * item it is worth as much as, or to {@code {"sells_as": id}}.
 */
public final class DefaultValuesModel {
    /** Holds functions only: never made. */
    private DefaultValuesModel() {}

    /** Reads the shipped file; anything wrong in it is a fault of the build and throws. */
    public static ShippedValues fromJson(JsonObject root) {
        Map<String, Copper> values = new LinkedHashMap<>();
        Map<String, String> follows = new LinkedHashMap<>();
        Map<String, String> sellsAs = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("values").entrySet()) {
            JsonElement value = entry.getValue();
            if (value.isJsonObject()) {
                sellsAs.put(entry.getKey(), value.getAsJsonObject().get("sells_as").getAsString());
            } else if (value.getAsJsonPrimitive().isString()) {
                follows.put(entry.getKey(), value.getAsString());
            } else {
                long copper = value.getAsBigDecimal().longValueExact();
                values.put(entry.getKey(), Copper.of(copper));
            }
        }
        return new ShippedValues(values, follows, sellsAs);
    }
}
