package com.equivalentaccess.features.surveyor.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CompassMetalsEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** The {@code metals} of {@code compasses/places.json}. */
public record CompassMetalsModel(int copper, int silver) {
    /** Reads {@code metals}; a share not given is the default, and one out of 1 to 100 is moved. */
    public static CompassMetalsModel fromJson(JsonObject root) {
        JsonElement given = root.get("metals");
        JsonObject metals =
                given != null && given.isJsonObject() ? given.getAsJsonObject() : new JsonObject();
        return new CompassMetalsModel(
                share(metals, "copper", Constants.Compass.DEFAULT_COPPER),
                share(metals, "silver", Constants.Compass.DEFAULT_SILVER));
    }

    /** A percentage of the file, else {@code otherwise}. */
    private static int share(JsonObject metals, String key, int otherwise) {
        JsonElement value = metals.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber())
            return otherwise;
        // clamped as a double, which a huge number cannot wrap around
        return (int) Math.max(1, Math.min(100, value.getAsDouble()));
    }

    /** The shares the file defines. */
    public CompassMetalsEntity toEntity() {
        return new CompassMetalsEntity(copper, silver);
    }
}
