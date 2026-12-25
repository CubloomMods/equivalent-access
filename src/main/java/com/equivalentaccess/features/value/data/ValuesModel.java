package com.equivalentaccess.features.value.data;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.value.domain.ValueOverrides;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * {@code values.json}: an object {@code values} of item id, or {@code #} and a tag id, to whole
 * copper.
 */
public record ValuesModel(Map<String, Long> values) {
    /** Keeps its own copy. */
    public ValuesModel {
        values = Map.copyOf(values);
    }

    /** Reads the file; an entry that is not a whole number of 0 or more is logged and left out. */
    public static ValuesModel fromJson(JsonObject root) {
        Map<String, Long> read = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("values").entrySet()) {
            try {
                long value = entry.getValue().getAsBigDecimal().longValueExact();
                if (value < 0) throw new ArithmeticException("below 0");
                read.put(entry.getKey(), value);
            } catch (RuntimeException ex) {
                ModConstants.LOG.warn(
                        "Left out the value of '{}': not a whole number of 0 or more",
                        entry.getKey());
            }
        }
        return new ValuesModel(read);
    }

    /** The entries split into items and tags. */
    public ValueOverrides toOverrides() {
        Map<String, Long> items = new LinkedHashMap<>();
        Map<String, Long> tags = new LinkedHashMap<>();
        values.forEach((key, value) -> {
            if (key.startsWith("#")) {
                tags.put(key.substring(1), value);
            } else {
                items.put(key, value);
            }
        });
        return new ValueOverrides(items, tags);
    }
}
