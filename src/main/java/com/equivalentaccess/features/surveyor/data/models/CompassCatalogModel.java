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

/** The whole of {@code compasses/places.json}. */
public record CompassCatalogModel(
        List<PlaceModel> places,
        int searchRings,
        int searchSeconds,
        CompassIconsModel icons,
        CompassMetalsModel metals) {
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
                    Constants.Mod.LOG.warn(
                            "compasses/places.json: '{}' is listed twice", place.id());
                }
            } catch (RuntimeException ex) {
                Constants.Mod.LOG.warn(
                        "compasses/places.json: skipped a place: {}", ex.getMessage());
            }
        }
        int radius =
                root.has("searchRings")
                        ? Math.max(1, root.get("searchRings").getAsInt())
                        : Constants.Compass.DEFAULT_RINGS;
        int seconds =
                root.has("searchSeconds")
                        ? Math.max(1, root.get("searchSeconds").getAsInt())
                        : Constants.Compass.DEFAULT_SECONDS;
        return new CompassCatalogModel(
                out,
                radius,
                seconds,
                CompassIconsModel.fromJson(root),
                CompassMetalsModel.fromJson(root));
    }

    /** The catalog the file defines. */
    public CompassCatalogEntity toEntity() {
        return new CompassCatalogEntity(
                places.stream().map(PlaceModel::toEntity).toList(),
                searchRings,
                searchSeconds,
                icons.toEntity(),
                metals.toEntity());
    }
}
