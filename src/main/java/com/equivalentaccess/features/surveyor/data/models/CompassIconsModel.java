package com.equivalentaccess.features.surveyor.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CompassIconsEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;

/** The {@code icons} of {@code compasses/places.json}. */
public record CompassIconsModel(
        Map<String, String> sources,
        Map<String, String> dimensions,
        Map<String, String> categories) {
    /** Keeps its own copies of the maps. */
    public CompassIconsModel {
        sources = Map.copyOf(sources);
        dimensions = Map.copyOf(dimensions);
        categories = Map.copyOf(categories);
    }

    /** Reads {@code icons} of the file; an entry that is not an item id is left out. */
    public static CompassIconsModel fromJson(JsonObject root) {
        JsonObject icons = object(root, "icons");
        return new CompassIconsModel(
                items(icons, "sources"), items(icons, "dimensions"), items(icons, "categories"));
    }

    /** The object under a key; empty when there is none. */
    private static JsonObject object(JsonObject root, String key) {
        JsonElement value = root.get(key);
        return value != null && value.isJsonObject() ? value.getAsJsonObject() : new JsonObject();
    }

    /** The entries of one map whose value is an item id. */
    private static Map<String, String> items(JsonObject icons, String key) {
        Map<String, String> out = new HashMap<>();
        object(icons, key)
                .entrySet()
                .forEach(entry -> {
                    JsonElement item = entry.getValue();
                    if (item.isJsonPrimitive()
                            && item.getAsString().matches(Constants.Compass.ID_PATTERN)) {
                        out.put(entry.getKey(), item.getAsString());
                    }
                });
        return out;
    }

    /** The icons the file defines. */
    public CompassIconsEntity toEntity() {
        return new CompassIconsEntity(sources, dimensions, categories);
    }
}
