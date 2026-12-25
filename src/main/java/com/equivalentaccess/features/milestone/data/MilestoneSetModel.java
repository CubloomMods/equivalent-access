package com.equivalentaccess.features.milestone.data;

import com.equivalentaccess.features.milestone.domain.MilestoneSet;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The whole of {@code milestones.json}. */
public record MilestoneSetModel(Map<String, String> facts, List<MilestoneModel> milestones) {
    /**
     * Reads the file.
     *
     * @throws IllegalArgumentException when a milestone has no condition or contradicts itself
     */
    public static MilestoneSetModel fromJson(JsonObject root) {
        Map<String, String> facts = new LinkedHashMap<>();
        if (root.has("facts")) {
            root.getAsJsonObject("facts")
                    .entrySet()
                    .forEach(f -> facts.put(f.getKey(), f.getValue().getAsString()));
        }
        List<MilestoneModel> out = new ArrayList<>();
        if (root.has("milestones")) {
            for (JsonElement element : root.getAsJsonArray("milestones")) {
                out.add(MilestoneModel.fromJson(element.getAsJsonObject(), facts));
            }
        }
        return new MilestoneSetModel(facts, out);
    }

    /** The set the file defines. */
    public MilestoneSet toEntity() {
        return new MilestoneSet(facts, milestones.stream().map(MilestoneModel::toEntity).toList());
    }
}
