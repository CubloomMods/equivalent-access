package com.equivalentaccess.features.economy.value.data.models;

import com.equivalentaccess.features.economy.money.domain.entities.CopperEntity;
import com.equivalentaccess.features.economy.value.domain.entities.ShippedValuesEntity;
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
    public static ShippedValuesEntity fromJson(JsonObject root) {
        Map<String, CopperEntity> values = new LinkedHashMap<>();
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
                values.put(entry.getKey(), CopperEntity.of(copper));
            }
        }
        return new ShippedValuesEntity(values, follows, sellsAs);
    }
}
