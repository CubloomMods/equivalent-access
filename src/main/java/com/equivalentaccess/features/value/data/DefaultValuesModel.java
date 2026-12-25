package com.equivalentaccess.features.value.data;

import com.equivalentaccess.features.value.domain.Recipe;
import com.equivalentaccess.features.value.domain.ShippedValues;
import com.equivalentaccess.shared.money.Copper;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** The file the mod ships: values, extra recipes and what survival cannot obtain. */
public final class DefaultValuesModel {
    private DefaultValuesModel() {}

    /** Reads the shipped file; anything wrong in it is a fault of the build and throws. */
    public static ShippedValues fromJson(JsonObject root) {
        Map<String, Copper> values = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("values").entrySet()) {
            long value = entry.getValue().getAsBigDecimal().longValueExact();
            values.put(entry.getKey(), Copper.of(value));
        }
        List<Recipe> recipes =
                root.getAsJsonArray("recipes").asList().stream()
                        .map(JsonElement::getAsJsonObject)
                        .map(DefaultValuesModel::recipe)
                        .toList();
        Set<String> unobtainable =
                root.getAsJsonArray("unobtainable").asList().stream()
                        .map(JsonElement::getAsString)
                        .collect(Collectors.toSet());
        return new ShippedValues(values, recipes, unobtainable);
    }

    private static Recipe recipe(JsonObject entry) {
        List<List<String>> ingredients =
                entry.getAsJsonArray("ingredients").asList().stream()
                        .map(JsonElement::getAsJsonArray)
                        .map(DefaultValuesModel::choices)
                        .toList();
        return new Recipe(
                entry.get("result").getAsString(), entry.get("count").getAsInt(), ingredients);
    }

    private static List<String> choices(JsonArray items) {
        return items.asList().stream().map(JsonElement::getAsString).toList();
    }
}
