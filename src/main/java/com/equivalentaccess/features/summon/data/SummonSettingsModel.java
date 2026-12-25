package com.equivalentaccess.features.summon.data;

import com.equivalentaccess.features.summon.domain.SummonSettings;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** {@code summon.json}. */
public record SummonSettingsModel(
        Set<String> allowed, boolean noLoot, List<LootCutModel> lootCuts) {
    /** Keeps its own copies of what it is given. */
    public SummonSettingsModel {
        allowed = Set.copyOf(allowed);
        lootCuts = List.copyOf(lootCuts);
    }

    /** Reads the file, filling in what it leaves out. */
    public static SummonSettingsModel fromJson(JsonObject root) {
        Set<String> ids = new HashSet<>();
        if (root.has("allowed")) {
            root.getAsJsonArray("allowed").forEach(e -> ids.add(e.getAsString()));
        }
        List<LootCutModel> cuts = new ArrayList<>();
        if (root.has("lootCuts")) {
            for (JsonElement e : root.getAsJsonArray("lootCuts")) {
                cuts.add(LootCutModel.fromJson(e.getAsJsonObject()));
            }
        }
        boolean noLoot = root.has("noLoot") && root.get("noLoot").getAsBoolean();
        return new SummonSettingsModel(ids, noLoot, cuts);
    }

    /** The settings the file defines. */
    public SummonSettings toEntity() {
        return new SummonSettings(
                allowed, noLoot, lootCuts.stream().map(LootCutModel::toEntity).toList());
    }
}
