package com.equivalentaccess.features.income.data;

import com.equivalentaccess.core.constants.ModConstants;
import com.equivalentaccess.features.income.domain.Generator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The whole of {@code generators.json}. */
public record GeneratorsModel(List<GeneratorModel> generators) {
    /** Keeps its own copies of what it is given. */
    public GeneratorsModel {
        generators = List.copyOf(generators);
    }

    /** Reads the file; a missing list is an empty one. */
    public static GeneratorsModel fromJson(JsonObject root) {
        List<GeneratorModel> out = new ArrayList<>();
        JsonArray list =
                root.has("generators") ? root.getAsJsonArray("generators") : new JsonArray();
        Set<String> ids = new HashSet<>();
        for (JsonElement element : list) {
            try {
                GeneratorModel model = GeneratorModel.fromJson(element.getAsJsonObject());
                if (ids.add(model.id())) {
                    out.add(model);
                } else {
                    ModConstants.LOG.warn("generators.json: '{}' is listed twice", model.id());
                }
            } catch (RuntimeException ex) {
                ModConstants.LOG.warn("generators.json: skipped a generator: {}", ex.getMessage());
            }
        }
        return new GeneratorsModel(List.copyOf(out));
    }

    /** The generators the file defines. */
    public List<Generator> toEntity() {
        return generators.stream().map(GeneratorModel::toEntity).toList();
    }
}
