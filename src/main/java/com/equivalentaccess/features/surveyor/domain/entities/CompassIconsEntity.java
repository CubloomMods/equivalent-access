package com.equivalentaccess.features.surveyor.domain.entities;

import java.util.Map;

/** The item icons a pack gives sources, by namespace, and dimensions, by id. */
public record CompassIconsEntity(Map<String, String> sources, Map<String, String> dimensions) {
    /** No icons of the pack's own. */
    public static final CompassIconsEntity NONE = new CompassIconsEntity(Map.of(), Map.of());

    /** Keeps its own copies of the maps. */
    public CompassIconsEntity {
        sources = Map.copyOf(sources);
        dimensions = Map.copyOf(dimensions);
    }
}
