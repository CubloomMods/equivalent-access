package com.equivalentaccess.features.rewards.data.models;

import com.equivalentaccess.features.economy.data.models.FactsModel;
import com.equivalentaccess.features.rewards.domain.entities.RewardSetEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The whole of {@code rewards/rewards.json}. */
public record RewardSetModel(Map<String, String> facts, List<RewardModel> rewards) {
    /** Keeps its own copies of what it is given. */
    public RewardSetModel {
        facts = Collections.unmodifiableMap(new LinkedHashMap<>(facts));
        rewards = List.copyOf(rewards);
    }

    /**
     * Reads the file.
     *
     * @throws IllegalArgumentException when a reward has no condition or contradicts itself
     */
    public static RewardSetModel fromJson(JsonObject root) {
        Map<String, String> facts = FactsModel.fromJson(root);
        List<RewardModel> out = new ArrayList<>();
        if (root.has("rewards")) {
            for (JsonElement element : root.getAsJsonArray("rewards")) {
                out.add(RewardModel.fromJson(element.getAsJsonObject(), facts));
            }
        }
        return new RewardSetModel(facts, out);
    }

    /** The set the file defines. */
    public RewardSetEntity toEntity() {
        return new RewardSetEntity(facts, rewards.stream().map(RewardModel::toEntity).toList());
    }
}
