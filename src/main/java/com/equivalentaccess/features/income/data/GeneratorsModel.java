package com.equivalentaccess.features.income.data;

import com.equivalentaccess.features.income.domain.Generator;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

/** The whole of {@code generators.json}. */
public record GeneratorsModel(List<GeneratorModel> generators) {
    /** Reads the file; a missing list is an empty one. */
    public static GeneratorsModel fromJson(JsonObject root) {
        List<GeneratorModel> out = new ArrayList<>();
        JsonArray list =
                root.has("generators") ? root.getAsJsonArray("generators") : new JsonArray();
        for (JsonElement element : list) {
            out.add(GeneratorModel.fromJson(element.getAsJsonObject()));
        }
        return new GeneratorsModel(List.copyOf(out));
    }

    /** The generators the file defines. */
    public List<Generator> toEntity() {
        return generators.stream().map(GeneratorModel::toEntity).toList();
    }
}
