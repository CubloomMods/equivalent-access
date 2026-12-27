package com.equivalentaccess.features.surveyor.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.LocatorSettingsEntity;
import com.google.gson.JsonObject;

/** {@code locator.json}. */
public record LocatorSettingsModel(long cost, int searchRadiusChunks) {
    /** Reads the file, filling in what it leaves out. */
    public static LocatorSettingsModel fromJson(JsonObject root) {
        long cost = root.has("cost") ? Math.max(0, root.get("cost").getAsLong()) : 0;
        int radius =
                root.has("searchRadiusChunks")
                        ? Math.max(1, root.get("searchRadiusChunks").getAsInt())
                        : Constants.Locator.DEFAULT_RADIUS_CHUNKS;
        return new LocatorSettingsModel(cost, radius);
    }

    /** The settings the file defines. */
    public LocatorSettingsEntity toEntity() {
        return new LocatorSettingsEntity(cost, searchRadiusChunks);
    }
}
