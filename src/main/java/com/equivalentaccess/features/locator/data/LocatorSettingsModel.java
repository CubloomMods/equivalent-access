package com.equivalentaccess.features.locator.data;

import com.equivalentaccess.core.constants.LocatorConstants;
import com.equivalentaccess.features.locator.domain.LocatorSettings;
import com.google.gson.JsonObject;

/** {@code locator.json}. */
public record LocatorSettingsModel(long emcCost, int searchRadiusChunks) {
    /** Reads the file, filling in what it leaves out. */
    public static LocatorSettingsModel fromJson(JsonObject root) {
        long cost = root.has("emcCost") ? Math.max(0, root.get("emcCost").getAsLong()) : 0;
        int radius =
                root.has("searchRadiusChunks")
                        ? Math.max(1, root.get("searchRadiusChunks").getAsInt())
                        : LocatorConstants.DEFAULT_RADIUS_CHUNKS;
        return new LocatorSettingsModel(cost, radius);
    }

    /** The settings the file defines. */
    public LocatorSettings toEntity() {
        return new LocatorSettings(emcCost, searchRadiusChunks);
    }
}
