package com.equivalentaccess.features.value.data;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.shared.money.Copper;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/** {@code values.json}: an object {@code values} of item id to whole copper. */
public record ValuesModel(Map<String, Copper> values) {
    /** Keeps its own copy. */
    public ValuesModel {
        values = Map.copyOf(values);
    }

    /** Reads the file; an entry that is not a whole number above zero is logged and left out. */
    public static ValuesModel fromJson(JsonObject root) {
        Map<String, Copper> read = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("values").entrySet()) {
            try {
                long value = entry.getValue().getAsBigDecimal().longValueExact();
                if (value < 1) throw new ArithmeticException("below 1");
                read.put(entry.getKey(), Copper.of(value));
            } catch (RuntimeException ex) {
                ModConstants.LOG.warn(
                        "Left out the value of '{}': not a whole number above zero",
                        entry.getKey());
            }
        }
        return new ValuesModel(read);
    }
}
