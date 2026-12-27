package com.equivalentaccess.features.surveyor.data.models;

import com.equivalentaccess.features.surveyor.domain.entities.PlaceEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** One entry of {@code places} in {@code compasses.json}. */
public record PlaceModel(
        String id,
        List<String> structures,
        Optional<String> name,
        long price,
        Optional<String> category,
        String look) {
    /** Keeps its own copy of the structures. */
    public PlaceModel {
        structures = List.copyOf(structures);
    }

    /**
     * Reads an entry. It names one {@code structure}, or a list of {@code structures} with an
     * {@code id} of their own; raises when it names neither.
     */
    public static PlaceModel fromJson(JsonObject root) {
        List<String> structures = new ArrayList<>();
        text(root, "structure").ifPresent(structures::add);
        JsonArray list =
                root.has("structures") ? root.getAsJsonArray("structures") : new JsonArray();
        for (JsonElement each : list) structures.add(each.getAsString());
        if (structures.isEmpty()) {
            throw new IllegalArgumentException("a place names no structure");
        }
        Optional<String> given = text(root, "id");
        if (given.isEmpty() && structures.size() > 1) {
            throw new IllegalArgumentException("a place of several structures needs an id");
        }
        String id = given.orElse(structures.get(0));
        long price = root.has("price") ? Math.max(0, root.get("price").getAsLong()) : 0;
        String look = text(root, "look").orElse(id.substring(id.indexOf(':') + 1));
        return new PlaceModel(
                id, structures, text(root, "name"), price, text(root, "category"), look);
    }

    /** A text of the entry that is there and not blank. */
    private static Optional<String> text(JsonObject root, String key) {
        return Optional.ofNullable(root.get(key))
                .map(JsonElement::getAsString)
                .filter(value -> !value.isBlank());
    }

    /** The place the entry defines. */
    public PlaceEntity toEntity() {
        return new PlaceEntity(id, structures, name, price, category, look);
    }
}
