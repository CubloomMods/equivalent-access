package com.equivalentaccess.features.milestones.data.models;

import com.equivalentaccess.features.economy.condition.data.models.FactsModel;
import com.equivalentaccess.features.milestones.domain.entities.MilestoneSetEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The whole of {@code milestones.json}. */
public record MilestoneSetModel(Map<String, String> facts, List<MilestoneModel> milestones) {
    /** Keeps its own copies of what it is given. */
    public MilestoneSetModel {
        facts = Collections.unmodifiableMap(new LinkedHashMap<>(facts));
        milestones = List.copyOf(milestones);
    }

    /**
     * Reads the file.
     *
     * @throws IllegalArgumentException when a milestone has no condition or contradicts itself
     */
    public static MilestoneSetModel fromJson(JsonObject root) {
        Map<String, String> facts = FactsModel.fromJson(root);
        List<MilestoneModel> out = new ArrayList<>();
        if (root.has("milestones")) {
            for (JsonElement element : root.getAsJsonArray("milestones")) {
                out.add(MilestoneModel.fromJson(element.getAsJsonObject(), facts));
            }
        }
        return new MilestoneSetModel(facts, out);
    }

    /** The set the file defines. */
    public MilestoneSetEntity toEntity() {
        return new MilestoneSetEntity(
                facts, milestones.stream().map(MilestoneModel::toEntity).toList());
    }
}
