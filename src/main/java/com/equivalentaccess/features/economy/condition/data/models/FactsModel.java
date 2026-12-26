package com.equivalentaccess.features.economy.condition.data.models;

import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/** The {@code facts} object of shop and milestone files: names for places in saved data. */
public final class FactsModel {
    /** Holds functions only: never made. */
    private FactsModel() {}

    /** The names a file declares, in file order; none when it has no {@code facts}. */
    public static Map<String, String> fromJson(JsonObject file) {
        Map<String, String> facts = new LinkedHashMap<>();
        if (file.has("facts")) {
            file.getAsJsonObject("facts")
                    .entrySet()
                    .forEach(f -> facts.put(f.getKey(), f.getValue().getAsString()));
        }
        return facts;
    }
}
