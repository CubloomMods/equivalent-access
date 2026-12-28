package com.equivalentaccess.features.economy.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.economy.domain.entities.ValueOverridesEntity;
import com.equivalentaccess.shared.config.models.ReportingModel;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * {@code values.json}: an object {@code values} of item id, or {@code #} and a tag id, to whole
 * copper; an item id may instead have {@code {"sells_as": id}}.
 *
 * @param values the entries that are a number
 * @param sellsAs the entries that name what an item trades as
 */
public record ValuesModel(
        Map<String, Long> values,
        Map<String, String> sellsAs,
        boolean builtInValues,
        List<String> problems)
        implements ReportingModel {
    /** Keeps its own copies. */
    public ValuesModel {
        values = Map.copyOf(values);
        sellsAs = Map.copyOf(sellsAs);
        problems = List.copyOf(problems);
    }

    /** Reads the file; an entry of no known form is logged and left out. */
    public static ValuesModel fromJson(JsonObject root) {
        Map<String, Long> numbers = new LinkedHashMap<>();
        Map<String, String> sellsAs = new LinkedHashMap<>();
        List<String> problems = new ArrayList<>();
        boolean builtIn = !root.has("builtInValues") || root.get("builtInValues").getAsBoolean();
        // a file that only turns the built-in values off needs no list
        JsonObject listed =
                root.has("values") || !root.has("builtInValues")
                        ? root.getAsJsonObject("values")
                        : new JsonObject();
        for (Map.Entry<String, JsonElement> entry : listed.entrySet()) {
            String key = entry.getKey();
            try {
                JsonElement value = entry.getValue();
                if (value.isJsonObject() && !key.startsWith("#")) {
                    sellsAs.put(key, value.getAsJsonObject().get("sells_as").getAsString());
                    continue;
                }
                long copper = value.getAsBigDecimal().longValueExact();
                if (copper < 0) throw new ArithmeticException("below 0");
                numbers.put(key, copper);
            } catch (RuntimeException ex) {
                problems.add("left out the value of '" + key + "'");
                Constants.Mod.LOG.warn(
                        "Left out the value of '{}': not a whole number of 0 or more, or sells_as",
                        key);
            }
        }
        return new ValuesModel(numbers, sellsAs, builtIn, problems);
    }

    /** The entries split into items, tags and what sells as something else. */
    public ValueOverridesEntity toOverrides() {
        Map<String, Long> items = new LinkedHashMap<>();
        Map<String, Long> tags = new LinkedHashMap<>();
        values.forEach((key, value) -> {
            if (key.startsWith("#")) {
                tags.put(key.substring(1), value);
            } else {
                items.put(key, value);
            }
        });
        return new ValueOverridesEntity(items, tags, sellsAs, builtInValues);
    }
}
