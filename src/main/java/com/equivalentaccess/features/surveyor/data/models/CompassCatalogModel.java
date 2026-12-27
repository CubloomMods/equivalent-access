package com.equivalentaccess.features.surveyor.data.models;

import com.equivalentaccess.core.constants.Constants;
import com.equivalentaccess.features.surveyor.domain.entities.CompassCatalogEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The whole of {@code compasses.json}. */
public record CompassCatalogModel(List<PlaceModel> places, int searchRadiusChunks) {
    /** Keeps its own copy of the places. */
    public CompassCatalogModel {
        places = List.copyOf(places);
    }

    /** Reads the file; a bad or repeated place is skipped with a warning. */
    public static CompassCatalogModel fromJson(JsonObject root) {
        List<PlaceModel> out = new ArrayList<>();
        JsonArray list = root.has("places") ? root.getAsJsonArray("places") : new JsonArray();
        Set<String> ids = new HashSet<>();
        for (JsonElement element : list) {
            try {
                PlaceModel place = PlaceModel.fromJson(element.getAsJsonObject());
                if (ids.add(place.id())) {
                    out.add(place);
                } else {
                    Constants.Mod.LOG.warn("compasses.json: '{}' is listed twice", place.id());
                }
            } catch (RuntimeException ex) {
                Constants.Mod.LOG.warn("compasses.json: skipped a place: {}", ex.getMessage());
            }
        }
        int radius =
                root.has("searchRadiusChunks")
                        ? Math.max(1, root.get("searchRadiusChunks").getAsInt())
                        : Constants.Compass.DEFAULT_RADIUS_CHUNKS;
        return new CompassCatalogModel(out, radius);
    }

    /** The catalog the file defines. */
    public CompassCatalogEntity toEntity() {
        return new CompassCatalogEntity(
                places.stream().map(PlaceModel::toEntity).toList(), searchRadiusChunks);
    }
}
