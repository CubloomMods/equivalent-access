package com.equivalentaccess.features.codex.data.models;

import com.equivalentaccess.features.codex.domain.entities.AccessSettingsEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/** {@code access.json}. */
public record AccessModel(boolean table, boolean tablet, boolean key) {
    /** Reads the file; a way it leaves out is on, and anything but true or false is rejected. */
    public static AccessModel fromJson(JsonObject root) {
        return new AccessModel(on(root, "table"), on(root, "tablet"), on(root, "key"));
    }

    /** Gson would read any text as false, so the type is checked first. */
    private static boolean on(JsonObject root, String name) {
        JsonElement value = root.get(name);
        if (value == null) return true;
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(name + " must be true or false, not " + value);
        }
        return value.getAsBoolean();
    }

    /** The settings the file defines. */
    public AccessSettingsEntity toEntity() {
        return new AccessSettingsEntity(table, tablet, key);
    }
}
