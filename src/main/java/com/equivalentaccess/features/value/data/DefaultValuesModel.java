package com.equivalentaccess.features.value.data;

import com.equivalentaccess.shared.money.Copper;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/** The values the mod ships with: what is dug, gathered or looted. */
public record DefaultValuesModel(Map<String, Copper> values) {
    /** Keeps its own copy. */
    public DefaultValuesModel {
        values = Map.copyOf(values);
    }

    /** Reads the shipped file; anything wrong in it is a fault of the build and throws. */
    public static DefaultValuesModel fromJson(JsonObject root) {
        Map<String, Copper> read = new LinkedHashMap<>();
        root.getAsJsonObject("values")
                .entrySet()
                .forEach(e ->
                        read.put(
                                e.getKey(),
                                Copper.of(e.getValue().getAsBigDecimal().longValueExact())));
        return new DefaultValuesModel(read);
    }
}
